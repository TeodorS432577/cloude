package pl.pvphud.compat;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.Sprite;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.text.Style;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.RotationAxis;

/** Rysowanie na ekranie (wersja dla MC 1.21–1.21.1). */
public final class Gfx {
    private static final Style SMOOTH = Style.EMPTY.withFont(Identifier.of("nonclient", "smooth"));
    /** Czy używać gładkiej czcionki (ustawiane przez moduł „Gładka czcionka”). */
    public static java.util.function.BooleanSupplier smoothFont = () -> false;

    private final DrawContext ctx;

    public Gfx(DrawContext ctx) {
        this.ctx = ctx;
    }

    private static TextRenderer font() {
        return MinecraftClient.getInstance().textRenderer;
    }

    public int width() {
        return ctx.getScaledWindowWidth();
    }

    public int height() {
        return ctx.getScaledWindowHeight();
    }

    public float guiScale() {
        return (float) MinecraftClient.getInstance().getWindow().getScaleFactor();
    }

    public int framebufferWidth() {
        return MinecraftClient.getInstance().getWindow().getFramebufferWidth();
    }

    public int framebufferHeight() {
        return MinecraftClient.getInstance().getWindow().getFramebufferHeight();
    }

    public void fill(int x1, int y1, int x2, int y2, int argb) {
        if (x2 > x1 && y2 > y1) ctx.fill(x1, y1, x2, y2, argb);
    }

    public void gradient(int x1, int y1, int x2, int y2, int top, int bottom) {
        if (x2 > x1 && y2 > y1) ctx.fillGradient(x1, y1, x2, y2, top, bottom);
    }

    private static Text styled(String s) {
        return Text.literal(s).setStyle(SMOOTH);
    }

    private static Text styled(Text t) {
        return t.copy().fillStyle(SMOOTH);
    }

    public void text(String s, int x, int y, int argb, boolean shadow) {
        if (smoothFont.getAsBoolean()) ctx.drawText(font(), styled(s), x, y, argb, shadow);
        else ctx.drawText(font(), s, x, y, argb, shadow);
    }

    public void text(Text t, int x, int y, int argb, boolean shadow) {
        ctx.drawText(font(), smoothFont.getAsBoolean() ? styled(t) : t, x, y, argb, shadow);
    }

    public static int textWidth(String s) {
        return smoothFont.getAsBoolean() ? font().getWidth(styled(s)) : font().getWidth(s);
    }

    public static int textWidth(Text t) {
        return font().getWidth(smoothFont.getAsBoolean() ? styled(t) : t);
    }

    public static String trim(String s, int maxWidth) {
        if (textWidth(s) <= maxWidth) return s;
        String t = s;
        while (!t.isEmpty() && textWidth(t + "…") > maxWidth) t = t.substring(0, t.length() - 1);
        return t + "…";
    }

    public void item(ItemStack stack, int x, int y) {
        ctx.drawItem(stack, x, y);
    }

    public void effectIcon(RegistryEntry<StatusEffect> effect, int x, int y, int size) {
        Sprite sprite = MinecraftClient.getInstance().getStatusEffectSpriteManager().getSprite(effect);
        ctx.drawSprite(x, y, 0, size, size, sprite);
    }

    /** Ikona z assets/nonclient/textures/gui/sprites/icon/<name>.png, zabarwiona kolorem argb. */
    public void icon(String name, int x, int y, int size, int argb) {
        com.mojang.blaze3d.systems.RenderSystem.enableBlend();
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor((argb >> 16 & 0xFF) / 255f, (argb >> 8 & 0xFF) / 255f,
                (argb & 0xFF) / 255f, (argb >>> 24) / 255f);
        ctx.drawGuiTexture(Identifier.of("nonclient", "icon/" + name), x, y, size, size);
        com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1f, 1f, 1f, 1f);
    }

    public void push() {
        ctx.getMatrices().push();
    }

    public void pop() {
        ctx.getMatrices().pop();
    }

    public void translate(float x, float y) {
        ctx.getMatrices().translate(x, y, 0);
    }

    public void scale(float s) {
        ctx.getMatrices().scale(s, s, 1);
    }

    /** Obrót w stopniach (zgodnie z ruchem wskazówek zegara na ekranie). */
    public void rotate(float degrees) {
        ctx.getMatrices().multiply(RotationAxis.POSITIVE_Z.rotationDegrees(degrees));
    }

    /** Rysuje wiele prostokątów naraz (szybciej, np. minimapa). */
    public void batch(Runnable drawing) {
        ctx.draw(drawing);
    }

    public void scissor(int x1, int y1, int x2, int y2) {
        ctx.enableScissor(x1, y1, x2, y2);
    }

    public void noScissor() {
        ctx.disableScissor();
    }
}
