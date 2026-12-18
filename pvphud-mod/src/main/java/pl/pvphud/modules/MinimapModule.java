package pl.pvphud.modules;

import net.minecraft.block.BlockState;
import net.minecraft.block.MapColor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.HostileEntity;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.FluidTags;
import net.minecraft.util.math.BlockPos;
import pl.pvphud.compat.Compat;
import pl.pvphud.compat.Gfx;
import pl.pvphud.gui.Draw;
import pl.pvphud.module.Category;
import pl.pvphud.module.Pos;
import pl.pvphud.module.HudModule;
import pl.pvphud.module.Modules;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.ChoiceSetting;
import pl.pvphud.setting.Setting.Section;
import pl.pvphud.setting.SliderSetting;
import pl.pvphud.waypoint.Waypoint;
import pl.pvphud.waypoint.Waypoints;

/** Minimapa z góry: kolory bloków z cieniowaniem wysokości, strzałka gracza, waypointy i inni gracze. */
public class MinimapModule extends HudModule {
    private final SliderSetting size = add(new SliderSetting("minimap_size", Section.GENERAL, 60, 180, 4, 80, v -> Math.round(v) + " px"));
    private final SliderSetting range = add(new SliderSetting("minimap_range", Section.GENERAL, 16, 96, 8, 40, v -> Math.round(v) + " bl."));
    private final ChoiceSetting shape = add(new ChoiceSetting("minimap_shape", Section.GENERAL, 0, "square", "circle"));
    private final BoolSetting coords = add(new BoolSetting("minimap_coords", Section.GENERAL, false));
    private final BoolSetting players = add(new BoolSetting("minimap_players", Section.GENERAL, true));
    private final BoolSetting mobs = add(new BoolSetting("minimap_mobs", Section.GENERAL, false));
    private final BoolSetting waypoints = add(new BoolSetting("minimap_waypoints", Section.GENERAL, true));
    private final BoolSetting north = add(new BoolSetting("minimap_north", Section.GENERAL, true));

    private static final int PAD = 3;

    private static final int CACHE = 256;            // bufor kolumn (większy niż 2 x maks. zasięg)
    private static final long EMPTY = Long.MIN_VALUE;
    private static final int NEW_PER_TICK = 1500;    // ile nowych kolumn liczyć na tick
    private static final int REFRESH_PER_TICK = 160; // ile starych kolumn odświeżać na tick (zmiany bloków)

    // kolory kolumn świata zapamiętane w buforze „zawijanym” (indeks = x, z modulo CACHE)
    private final long[] cacheKey = new long[CACHE * CACHE];
    private final int[] cacheColor = new int[CACHE * CACHE];
    private final int[] cacheHeight = new int[CACHE * CACHE];
    private String cacheDimension = "";
    private int cacheY = Integer.MIN_VALUE;
    private int refreshCursor;

    // gotowa lista prostokątów do narysowania (x0, wiersz, x1, kolor) – liczona tylko po zmianie
    private int[] runs = new int[0];
    private int runCount;
    private int mapRadius;
    private int centerX, centerZ;
    private boolean builtCircle;
    private boolean dirty = true;

    public MinimapModule() {
        super("minimap", Category.HUD, Items.FILLED_MAP, false, Pos.topRight(2, 58));
        java.util.Arrays.fill(cacheKey, EMPTY);
    }

    // ---------- zbieranie kolorów mapy ----------

    private static long key(int x, int z) {
        return ((long) x << 32) ^ (z & 0xFFFFFFFFL);
    }

    private static int index(int x, int z) {
        return Math.floorMod(x, CACHE) + Math.floorMod(z, CACHE) * CACHE;
    }

    @Override
    public void tick(MinecraftClient client) {
        if (!isEnabled() || client.world == null || client.player == null) return;
        ClientWorld world = client.world;
        ClientPlayerEntity player = client.player;
        boolean cave = world.getDimension().hasCeiling();
        String dim = Waypoints.dimension();
        int py = player.getBlockY();
        if (!dim.equals(cacheDimension) || (cave && Math.abs(py - cacheY) > 3)) {
            java.util.Arrays.fill(cacheKey, EMPTY);
            cacheDimension = dim;
            cacheY = py;
            dirty = true;
        }
        int r = range.i(), n = 2 * r;
        int cx = player.getBlockX(), cz = player.getBlockZ();
        BlockPos.Mutable pos = new BlockPos.Mutable();

        int budget = NEW_PER_TICK;
        outer:
        for (int j = 0; j < n; j++) {
            for (int i = 0; i < n; i++) {
                int x = cx - r + i, z = cz - r + j;
                int idx = index(x, z);
                if (cacheKey[idx] == key(x, z)) continue;
                if (sample(world, pos, x, z, cave, cacheY + 2, idx)) {
                    dirty = true;
                    if (--budget <= 0) break outer;
                }
            }
        }
        for (int k = 0; k < REFRESH_PER_TICK; k++) {
            refreshCursor = (refreshCursor + 1) % (n * n);
            int x = cx - r + refreshCursor % n, z = cz - r + refreshCursor / n;
            int idx = index(x, z);
            if (cacheKey[idx] != key(x, z)) continue;
            int oldColor = cacheColor[idx], oldHeight = cacheHeight[idx];
            sample(world, pos, x, z, cave, cacheY + 2, idx);
            if (cacheColor[idx] != oldColor || cacheHeight[idx] != oldHeight) dirty = true;
        }
        if (dirty || cx != centerX || cz != centerZ || r != mapRadius || builtCircle != circle()) {
            buildRuns(r, cx, cz);
            dirty = false;
        }
    }

    /** Liczy kolor i wysokość jednej kolumny; false, gdy chunk nie jest wczytany. */
    private boolean sample(ClientWorld world, BlockPos.Mutable pos, int x, int z, boolean cave, int startY, int idx) {
        if (!world.getChunkManager().isChunkLoaded(x >> 4, z >> 4)) return false;
        int y = cave ? caveTop(world, pos, x, startY, z) : Compat.topY(world, x, z) - 1;
        int color;
        if (y == Integer.MIN_VALUE || y < world.getBottomY()) {
            color = -1;
            y = Integer.MIN_VALUE;
        } else {
            pos.set(x, y, z);
            BlockState state = world.getBlockState(pos);
            if (state.getFluidState().isIn(FluidTags.WATER)) {
                int depth = 0;
                while (depth < 8 && world.getFluidState(pos.move(0, -1, 0)).isIn(FluidTags.WATER)) depth++;
                color = shade(MapColor.WATER_BLUE.color, 1.0f - depth * 0.05f);
            } else {
                MapColor mc = state.getMapColor(world, pos.set(x, y, z));
                color = mc == MapColor.CLEAR ? 0x404040 : mc.color;
            }
        }
        cacheKey[idx] = key(x, z);
        cacheColor[idx] = color;
        cacheHeight[idx] = y;
        return true;
    }

    /** Lista prostokątów (sklejone sąsiednie piksele tego samego koloru) z cieniowaniem wysokości. */
    private void buildRuns(int r, int cx, int cz) {
        int n = 2 * r;
        float lim = r - 1f;
        boolean round = circle();
        int[] out = new int[Math.max(64, runs.length)];
        int count = 0;
        for (int j = 0; j < n; j++) {
            int runStart = 0, runColor = 0;
            for (int i = 0; i <= n; i++) {
                int color = 0;
                if (i < n) {
                    float rx = i + 0.5f - r, ry = j + 0.5f - r;
                    boolean in = round ? rx * rx + ry * ry <= lim * lim : Math.abs(rx) <= lim && Math.abs(ry) <= lim;
                    if (in) color = pixel(cx - r + i, cz - r + j);
                }
                if (color != runColor) {
                    if (runColor != 0) {
                        if (count + 4 > out.length) out = java.util.Arrays.copyOf(out, out.length * 2);
                        out[count++] = runStart;
                        out[count++] = j;
                        out[count++] = i;
                        out[count++] = runColor;
                    }
                    runStart = i;
                    runColor = color;
                }
            }
        }
        runs = out;
        runCount = count;
        mapRadius = r;
        centerX = cx;
        centerZ = cz;
        builtCircle = round;
    }

    /** Kolor piksela z cieniowaniem jak na mapach (wyżej niż sąsiad z północy = jaśniej, niżej = ciemniej). */
    private int pixel(int x, int z) {
        int idx = index(x, z);
        if (cacheKey[idx] != key(x, z) || cacheColor[idx] < 0) return 0;
        int h = cacheHeight[idx];
        int ni = index(x, z - 1);
        int hn = cacheKey[ni] == key(x, z - 1) ? cacheHeight[ni] : h;
        float f = hn == Integer.MIN_VALUE || h == hn ? 1f : (h > hn ? 1.12f : 0.82f);
        return 0xFF000000 | shade(cacheColor[idx], f);
    }

    /** W Netherze: pierwszy blok z wolnym miejscem nad nim, idąc w dół od gracza. */
    private static int caveTop(ClientWorld world, BlockPos.Mutable pos, int x, int startY, int z) {
        boolean air = false;
        for (int y = startY; y > startY - 40; y--) {
            BlockState s = world.getBlockState(pos.set(x, y, z));
            if (s.isAir()) air = true;
            else if (air) return y;
        }
        return Integer.MIN_VALUE;
    }

    private static int shade(int rgb, float f) {
        int r = Math.min(255, Math.round((rgb >> 16 & 0xFF) * f));
        int g = Math.min(255, Math.round((rgb >> 8 & 0xFF) * f));
        int b = Math.min(255, Math.round((rgb & 0xFF) * f));
        return r << 16 | g << 8 | b;
    }

    // ---------- rysowanie ----------

    private boolean circle() {
        return shape.is("circle");
    }

    @Override
    public int width(boolean preview) {
        return size.i();
    }

    @Override
    public int height(boolean preview) {
        return size.i() + (coords.on() ? 12 : 0);
    }

    @Override
    public void render(Gfx g, boolean preview) {
        MinecraftClient c = MinecraftClient.getInstance();
        int s = size.i();
        int inner = s - 2 * PAD;
        float half = s / 2f;

        // tło i ramka
        int frame = 0xFF000000 | textColor.get();
        if (circle()) {
            disc(g, half, half, half, background.on() ? (backgroundColor() | 0x80000000) : 0x80000000);
            disc(g, half, half, half - 1, 0xFF101216);
        } else {
            drawBackground(g, 0, 0, s, s);
            Draw.rect(g, PAD - 1, PAD - 1, inner + 2, inner + 2, 2, 0xFF101216);
        }

        ClientPlayerEntity p = c.player;
        int r = mapRadius;
        int n = 2 * r;
        if (p != null && n > 0 && runCount > 0) {
            float pixel = inner / (float) n;
            float offX = (float) (centerX - p.getX());
            float offZ = (float) (centerZ - p.getZ());
            g.push();
            g.translate(PAD, PAD);
            g.scale(pixel);
            g.translate(offX, offZ);
            final int[] list = runs;
            final int count = runCount;
            g.batch(() -> {
                for (int k = 0; k < count; k += 4) g.fill(list[k], list[k + 1], list[k + 2], list[k + 1] + 1, list[k + 3]);
            });
            g.pop();

            // kropki: inni gracze, moby, waypointy
            float scale = inner / (float) n;
            if (mobs.on() && c.world != null) {
                for (Entity e : c.world.getEntities()) {
                    if (e instanceof HostileEntity) dot(g, e.getX() - p.getX(), e.getZ() - p.getZ(), scale, half, 0xFFFF5555, 2, false);
                }
            }
            if (players.on() && c.world != null) {
                for (AbstractClientPlayerEntity o : c.world.getPlayers()) {
                    if (o != p) dot(g, o.getX() - p.getX(), o.getZ() - p.getZ(), scale, half, 0xFFFFFFFF, 3, false);
                }
            }
            if (waypoints.on() && Modules.WAYPOINTS.isEnabled()) {
                String dim = Waypoints.dimension();
                for (Waypoint w : Waypoints.current()) {
                    if (w.visible && dim.equals(w.dimension)) {
                        dot(g, w.x + 0.5 - p.getX(), w.z + 0.5 - p.getZ(), scale, half, 0xFF000000 | w.color, 4, true);
                    }
                }
            }

            // strzałka gracza
            g.push();
            g.translate(half, half);
            g.rotate(p.getYaw() + 180f);
            arrow(g);
            g.pop();
        } else {
            Draw.centered(g, "…", (int) half, (int) half - 4, 0xFFAAAAAA, false);
        }

        if (north.on()) {
            int ny = circle() ? 2 : PAD + 1;
            g.text("N", Math.round(half) - Gfx.textWidth("N") / 2, ny, 0xFFFF5555, true);
        }
        if (!circle()) Draw.outline(g, PAD - 1, PAD - 1, inner + 2, inner + 2, (frame & 0x00FFFFFF) | 0x50000000);

        if (coords.on()) {
            String t = p != null ? p.getBlockX() + ", " + p.getBlockY() + ", " + p.getBlockZ() : "0, 64, 0";
            if (background.on() && backgroundOpacity.get() > 0) {
                Draw.rect(g, 0, s + 1, s, 11, rounded.on() ? 3 : 0, backgroundColor());
            }
            drawText(g, Gfx.trim(t, s - 2), Math.round(half) - Gfx.textWidth(Gfx.trim(t, s - 2)) / 2, s + 3);
        }
    }

    /** Kropka na mapie; poza zasięgiem przyklejona do krawędzi (gdy clamp). */
    private void dot(Gfx g, double dx, double dz, float scale, float half, int color, int sizePx, boolean clamp) {
        float x = (float) dx * scale, y = (float) dz * scale;
        float max = half - PAD - sizePx / 2f - 1;
        if (circle()) {
            float d = (float) Math.sqrt(x * x + y * y);
            if (d > max) {
                if (!clamp) return;
                x = x / d * max;
                y = y / d * max;
            }
        } else if (Math.abs(x) > max || Math.abs(y) > max) {
            if (!clamp) return;
            x = Math.max(-max, Math.min(max, x));
            y = Math.max(-max, Math.min(max, y));
        }
        int px = Math.round(half + x - sizePx / 2f), py = Math.round(half + y - sizePx / 2f);
        g.fill(px - 1, py - 1, px + sizePx + 1, py + sizePx + 1, 0xC0000000);
        g.fill(px, py, px + sizePx, py + sizePx, color);
    }

    /** Strzałka skierowana w górę, środek w (0, 0). */
    private static void arrow(Gfx g) {
        for (int pass = 0; pass < 2; pass++) {
            int color = pass == 0 ? 0xE0000000 : 0xFFFFFFFF;
            int grow = pass == 0 ? 1 : 0;
            for (int row = 0; row < 7; row++) {
                int w = row < 5 ? row : 6 - row + 2;
                int y = row - 4;
                if (row >= 5) {
                    // wcięcie z tyłu strzałki
                    g.fill(-4 - grow, y, -1, y + 1 + grow, color);
                    g.fill(2, y, 5 + grow, y + 1 + grow, color);
                } else {
                    g.fill(-w - grow, y - grow, w + 1 + grow, y + 1 + grow, color);
                }
            }
        }
    }

    /** Wypełnione koło (rząd po rzędzie). */
    private static void disc(Gfx g, float cx, float cy, float radius, int color) {
        int r = (int) Math.ceil(radius);
        for (int y = -r; y < r; y++) {
            float yy = y + 0.5f;
            float hw = (float) Math.sqrt(Math.max(0, radius * radius - yy * yy));
            int x1 = Math.round(cx - hw), x2 = Math.round(cx + hw);
            g.fill(x1, Math.round(cy) + y, x2, Math.round(cy) + y + 1, color);
        }
    }
}
