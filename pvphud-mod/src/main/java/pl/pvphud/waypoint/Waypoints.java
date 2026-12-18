package pl.pvphud.waypoint;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ServerInfo;
import pl.pvphud.PvpHudClient;
import pl.pvphud.compat.Compat;

import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Waypointy zapisane osobno dla każdego świata i serwera (config/pvphud-waypoints.json). */
public final class Waypoints {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("nonclient-waypoints.json");
    private static final Path OLD_FILE = FabricLoader.getInstance().getConfigDir().resolve("pvphud-waypoints.json");
    private static final Type TYPE = new TypeToken<LinkedHashMap<String, List<Waypoint>>>() {
    }.getType();
    /** Kolory nowych waypointów (bez czarnego i szarych). */
    public static final int[] COLORS = {0xFF5555, 0xFFAA00, 0xFFFF55, 0x55FF55, 0x55FFFF, 0x5599FF, 0xAA66FF, 0xFF77CC};

    private static Map<String, List<Waypoint>> data;

    private Waypoints() {
    }

    /** Klucz obecnego świata: folder zapisu w trybie jednoosobowym albo adres serwera. */
    public static String worldKey() {
        MinecraftClient c = MinecraftClient.getInstance();
        String sp = Compat.singleplayerWorld();
        if (sp != null) return "sp:" + sp;
        ServerInfo info = c.getCurrentServerEntry();
        if (info != null) return "mp:" + info.address;
        return "other";
    }

    public static String dimension() {
        MinecraftClient c = MinecraftClient.getInstance();
        return c.world == null ? "" : c.world.getRegistryKey().getValue().toString();
    }

    public static List<Waypoint> current() {
        load();
        return data.computeIfAbsent(worldKey(), k -> new ArrayList<>());
    }

    public static Waypoint add(String name, int x, int y, int z, int color, boolean death) {
        Waypoint w = new Waypoint();
        w.name = name;
        w.x = x;
        w.y = y;
        w.z = z;
        w.color = color;
        w.dimension = dimension();
        w.death = death;
        current().add(w);
        save();
        return w;
    }

    public static void remove(Waypoint w) {
        current().remove(w);
        save();
    }

    public static int nextColor() {
        return COLORS[current().size() % COLORS.length];
    }

    public static void load() {
        if (data != null) return;
        Map<String, List<Waypoint>> loaded = null;
        Path source = Files.exists(FILE) ? FILE : OLD_FILE;
        if (Files.exists(source)) {
            try (Reader r = Files.newBufferedReader(source)) {
                loaded = GSON.fromJson(r, TYPE);
            } catch (Exception e) {
                PvpHudClient.LOGGER.warn("Nie udało się wczytać {}: {}", FILE, e.toString());
            }
        }
        data = loaded != null ? loaded : new LinkedHashMap<>();
    }

    public static void save() {
        if (data == null) return;
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer w = Files.newBufferedWriter(FILE)) {
                GSON.toJson(data, TYPE, w);
            }
        } catch (Exception e) {
            PvpHudClient.LOGGER.warn("Nie udało się zapisać {}: {}", FILE, e.toString());
        }
    }
}
