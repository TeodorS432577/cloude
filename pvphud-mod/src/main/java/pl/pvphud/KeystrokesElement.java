package pl.pvphud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.Util;

/** Klawisze W A S D, przyciski myszy z CPS i spacja; wciśnięte płynnie się podświetlają. */
public class KeystrokesElement extends HudElement {
    private static final int KEY = 22;
    private static final int GAP = 2;
    private static final int WIDTH = 3 * KEY + 2 * GAP;
    private static final int SPACE_HEIGHT = 10;
    private static final int PRESSED_BG = 0xC8FFFFFF;

    private final float[] anim = new float[7];
    private long lastNanos = Util.getMeasuringTimeNano();

    public KeystrokesElement(double defaultX, double defaultY) {
        super("keystrokes", defaultX, defaultY);
    }

    @Override
    public int width(MinecraftClient client, boolean preview) {
        return WIDTH;
    }

    @Override
    public int height(MinecraftClient client, boolean preview) {
        return 3 * KEY + 3 * GAP + SPACE_HEIGHT;
    }

    @Override
    public void render(DrawContext ctx, MinecraftClient client, int x, int y, boolean preview) {
        GameOptions o = client.options;
        long now = Util.getMeasuringTimeNano();
        float step = Math.min(1f, (now - lastNanos) / 1_000_000_000f * 12f);
        lastNanos = now;

        KeyBinding[] keys = {o.forwardKey, o.leftKey, o.backKey, o.rightKey, o.attackKey, o.useKey, o.jumpKey};
        for (int i = 0; i < keys.length; i++) {
            float target = keys[i].isPressed() ? 1f : 0f;
            anim[i] += (target - anim[i]) * step;
        }

        int row2 = y + KEY + GAP;
        int row3 = row2 + KEY + GAP;
        int row4 = row3 + KEY + GAP;
        int half = (WIDTH - GAP) / 2;

        key(ctx, client, x + KEY + GAP, y, KEY, KEY, o.forwardKey.getBoundKeyLocalizedText(), null, anim[0]);
        key(ctx, client, x, row2, KEY, KEY, o.leftKey.getBoundKeyLocalizedText(), null, anim[1]);
        key(ctx, client, x + KEY + GAP, row2, KEY, KEY, o.backKey.getBoundKeyLocalizedText(), null, anim[2]);
        key(ctx, client, x + 2 * (KEY + GAP), row2, KEY, KEY, o.rightKey.getBoundKeyLocalizedText(), null, anim[3]);
        key(ctx, client, x, row3, half, KEY, Text.translatable("pvphud.lmb"), Cps.left() + " CPS", anim[4]);
        key(ctx, client, x + half + GAP, row3, WIDTH - half - GAP, KEY, Text.translatable("pvphud.rmb"), Cps.right() + " CPS", anim[5]);

        // spacja: ramka z kreską na środku
        float a = anim[6];
        ctx.fill(x, row4, x + WIDTH, row4 + SPACE_HEIGHT, lerpColor(HudElement.BG, PRESSED_BG, a));
        int lineColor = lerpColor(HudConfig.get().textColor(), 0xFF000000, a);
        int mid = row4 + SPACE_HEIGHT / 2;
        ctx.fill(x + WIDTH / 2 - 14, mid, x + WIDTH / 2 + 14, mid + 1, lineColor);
    }

    private static void key(DrawContext ctx, MinecraftClient client, int x, int y, int w, int h,
                            Text label, String small, float pressed) {
        TextRenderer tr = client.textRenderer;
        ctx.fill(x, y, x + w, y + h, lerpColor(HudElement.BG, PRESSED_BG, pressed));
        int color = lerpColor(HudConfig.get().textColor(), 0xFF000000, pressed);

        int labelY = small == null ? y + (h - 8) / 2 : y + 3;
        float scale = Math.min(1f, (w - 4) / (float) Math.max(1, tr.getWidth(label)));
        drawCentered(ctx, tr, label, x + w / 2f, labelY, scale, color);
        if (small != null) drawCentered(ctx, tr, Text.literal(small), x + w / 2f, y + 13, 0.6f, color);
    }

    private static void drawCentered(DrawContext ctx, TextRenderer tr, Text text, float cx, float y, float scale, int color) {
        MatrixStack m = ctx.getMatrices();
        m.push();
        m.translate(cx, y, 0);
        m.scale(scale, scale, 1);
        ctx.drawText(tr, text, -tr.getWidth(text) / 2, 0, color, false);
        m.pop();
    }

    private static int lerpColor(int from, int to, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int a = lerp(from >>> 24, to >>> 24, t);
        int r = lerp(from >> 16 & 0xFF, to >> 16 & 0xFF, t);
        int g = lerp(from >> 8 & 0xFF, to >> 8 & 0xFF, t);
        int b = lerp(from & 0xFF, to & 0xFF, t);
        return a << 24 | r << 16 | g << 8 | b;
    }

    private static int lerp(int a, int b, float t) {
        return Math.round(a + (b - a) * t);
    }
}
