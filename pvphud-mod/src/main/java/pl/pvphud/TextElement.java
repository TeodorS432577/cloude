package pl.pvphud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

import java.util.List;
import java.util.function.BiFunction;

/** Element z tekstem w półprzezroczystej ramce. */
public class TextElement extends HudElement {
    private static final int PAD = 4;
    private static final int MIN_WIDTH = 46;

    private final BiFunction<MinecraftClient, Boolean, List<Text>> lines;
    private final boolean centered;

    public TextElement(String id, double defaultX, double defaultY, boolean centered,
                       BiFunction<MinecraftClient, Boolean, List<Text>> lines) {
        super(id, defaultX, defaultY);
        this.lines = lines;
        this.centered = centered;
    }

    private List<Text> lines(MinecraftClient client, boolean preview) {
        return lines.apply(client, preview);
    }

    @Override
    public boolean visible(MinecraftClient client, boolean preview) {
        return !lines(client, preview).isEmpty();
    }

    @Override
    public int width(MinecraftClient client, boolean preview) {
        int w = 0;
        for (Text t : lines(client, preview)) w = Math.max(w, client.textRenderer.getWidth(t));
        return Math.max(MIN_WIDTH, w + 2 * PAD);
    }

    @Override
    public int height(MinecraftClient client, boolean preview) {
        return Math.max(1, lines(client, preview).size()) * 10 + 2 * PAD - 1;
    }

    @Override
    public void render(DrawContext ctx, MinecraftClient client, int x, int y, boolean preview) {
        HudConfig cfg = HudConfig.get();
        List<Text> list = lines(client, preview);
        int w = width(client, preview);
        int h = height(client, preview);
        if (cfg.background) ctx.fill(x, y, x + w, y + h, BG);
        TextRenderer tr = client.textRenderer;
        for (int i = 0; i < list.size(); i++) {
            Text t = list.get(i);
            int tx = centered ? x + (w - tr.getWidth(t)) / 2 : x + PAD;
            ctx.drawTextWithShadow(tr, t, tx, y + PAD + i * 10, cfg.textColor());
        }
    }
}
