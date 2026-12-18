package pl.pvphud.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Items;
import pl.pvphud.compat.Gfx;
import pl.pvphud.gui.Draw;
import pl.pvphud.module.Category;
import pl.pvphud.module.Module;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.ChoiceSetting;
import pl.pvphud.setting.ColorSetting;
import pl.pvphud.setting.Setting.Section;
import pl.pvphud.setting.SliderSetting;

/** Własny celownik: styl, rozmiar, przerwa, grubość, kolor i obrys. */
public class CrosshairModule extends Module {
    private final ChoiceSetting style = add(new ChoiceSetting("crosshair_style", Section.GENERAL, 0, "cross", "cross_dot", "dot", "t_shape"));
    private final SliderSetting size = add(new SliderSetting("crosshair_size", Section.GENERAL, 1, 15, 1, 5, SliderSetting::integer));
    private final SliderSetting gap = add(new SliderSetting("crosshair_gap", Section.GENERAL, 0, 10, 1, 0, SliderSetting::integer));
    private final SliderSetting thickness = add(new SliderSetting("crosshair_thickness", Section.GENERAL, 1, 5, 1, 1, SliderSetting::integer));
    private final ColorSetting color = add(new ColorSetting("crosshair_color", Section.STYLE, 0x99CCFF));
    private final BoolSetting chroma = add(new BoolSetting("chroma", Section.STYLE, false));
    private final BoolSetting outline = add(new BoolSetting("crosshair_outline", Section.STYLE, false));

    public CrosshairModule() {
        super("crosshair", Category.VISUAL, Items.TARGET, true);
    }

    public boolean replacesVanilla() {
        MinecraftClient c = MinecraftClient.getInstance();
        return isEnabled() && !c.getDebugHud().shouldShowDebugHud();
    }

    public void render(Gfx g) {
        MinecraftClient c = MinecraftClient.getInstance();
        if (!isEnabled() || !c.options.getPerspective().isFirstPerson()) return;
        drawAt(g, g.framebufferWidth() / 2, g.framebufferHeight() / 2);
    }

    @Override
    public int previewHeight() {
        return 54;
    }

    @Override
    public void renderPreview(Gfx g, int centerX, int centerY) {
        float gs = g.guiScale();
        drawAt(g, Math.round(centerX * gs), Math.round(centerY * gs));
    }

    /** Rysuje celownik w punkcie (cx, cy) w prawdziwych pikselach okna. */
    private void drawAt(Gfx g, int cx, int cy) {
        float gs = g.guiScale();
        int unit = Math.max(1, Math.round(gs / 2f));
        int len = size.i() * unit, gp = gap.i() * unit, th = thickness.i() * unit;
        int col = chroma.on() ? Draw.chroma(0) : color.argb();
        int half = th / 2;

        g.push();
        g.scale(1f / gs);
        for (int pass = outline.on() ? 0 : 1; pass < 2; pass++) {
            int o = pass == 0 ? unit : 0;
            int c2 = pass == 0 ? 0xB0000000 : col;
            if (!style.is("dot")) {
                bar(g, cx - gp - len, cy - half, len, th, o, c2);           // lewo
                bar(g, cx + gp + (th % 2), cy - half, len, th, o, c2);      // prawo
                if (!style.is("t_shape")) bar(g, cx - half, cy - gp - len, th, len, o, c2); // góra
                bar(g, cx - half, cy + gp + (th % 2), th, len, o, c2);      // dół
            }
            if (style.is("dot") || style.is("cross_dot")) bar(g, cx - half, cy - half, th, th, o, c2);
        }
        g.pop();
    }

    private static void bar(Gfx g, int x, int y, int w, int h, int grow, int color) {
        g.fill(x - grow, y - grow, x + w + grow, y + h + grow, color);
    }
}
