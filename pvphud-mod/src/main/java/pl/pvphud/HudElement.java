package pl.pvphud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import net.minecraft.util.math.MathHelper;

/** Jeden element HUD-a, który można włączyć, wyłączyć i przesunąć myszką. */
public abstract class HudElement {
    public static final int MARGIN = 2;
    public static final int BG = 0x6F000000;

    private final String id;
    private final double defaultX;
    private final double defaultY;

    protected HudElement(String id, double defaultX, double defaultY) {
        this.id = id;
        this.defaultX = defaultX;
        this.defaultY = defaultY;
    }

    public String id() {
        return id;
    }

    public double defaultX() {
        return defaultX;
    }

    public double defaultY() {
        return defaultY;
    }

    public Text name() {
        return Text.translatable("pvphud.element." + id);
    }

    /** Czy element ma się teraz rysować (np. napis sprintu tylko podczas sprintu). */
    public boolean visible(MinecraftClient client, boolean preview) {
        return true;
    }

    public abstract int width(MinecraftClient client, boolean preview);

    public abstract int height(MinecraftClient client, boolean preview);

    /** preview = rysowanie w menu edycji (pokazuje przykładowe dane). */
    public abstract void render(DrawContext ctx, MinecraftClient client, int x, int y, boolean preview);

    public int screenX(HudConfig.Element cfg, int screenWidth, int width) {
        return MARGIN + (int) Math.round(MathHelper.clamp(cfg.x, 0, 1) * Math.max(0, screenWidth - width - 2 * MARGIN));
    }

    public int screenY(HudConfig.Element cfg, int screenHeight, int height) {
        return MARGIN + (int) Math.round(MathHelper.clamp(cfg.y, 0, 1) * Math.max(0, screenHeight - height - 2 * MARGIN));
    }

    /** Zapisuje nową pozycję w pikselach jako ułamek wolnego miejsca. */
    public void moveTo(HudConfig.Element cfg, int x, int y, int screenWidth, int screenHeight, int width, int height) {
        int freeX = screenWidth - width - 2 * MARGIN;
        int freeY = screenHeight - height - 2 * MARGIN;
        cfg.x = freeX <= 0 ? 0 : MathHelper.clamp((x - MARGIN) / (double) freeX, 0, 1);
        cfg.y = freeY <= 0 ? 0 : MathHelper.clamp((y - MARGIN) / (double) freeY, 0, 1);
    }
}
