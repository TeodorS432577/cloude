package pl.pvphud.module;

import net.minecraft.item.Item;
import pl.pvphud.compat.Gfx;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.Setting.Section;

import java.util.ArrayList;
import java.util.List;

/** Moduł HUD pokazujący jedną lub kilka linijek tekstu w ramce. */
public abstract class TextModule extends HudModule {
    private static final int PAD_X = 5;
    private static final int PAD_Y = 4;
    private static final int LINE = 10;
    private static final int MIN_WIDTH = 50;

    public final BoolSetting brackets;
    private List<String> lines = List.of();

    protected TextModule(String id, Category category, Item icon, boolean defaultEnabled,
                         Pos defaultPos, boolean defaultBrackets) {
        super(id, category, icon, defaultEnabled, defaultPos);
        brackets = add(new BoolSetting("brackets", Section.STYLE, defaultBrackets));
    }

    /** Linijki tekstu; pusta lista = moduł niewidoczny. */
    protected abstract List<String> lines(boolean preview);

    @Override
    public void prepare(boolean preview) {
        List<String> raw = lines(preview);
        if (brackets.on() && raw.size() == 1) {
            List<String> b = new ArrayList<>();
            b.add("[" + raw.get(0) + "]");
            lines = b;
        } else {
            lines = raw;
        }
    }

    @Override
    public boolean visible(boolean preview) {
        return !lines.isEmpty();
    }

    @Override
    public int width(boolean preview) {
        int w = 0;
        for (String s : lines) w = Math.max(w, Gfx.textWidth(s));
        return Math.max(lines.size() == 1 ? MIN_WIDTH : 0, w + 2 * PAD_X);
    }

    @Override
    public int height(boolean preview) {
        return Math.max(1, lines.size()) * LINE + 2 * PAD_Y - 2;
    }

    @Override
    public void render(Gfx g, boolean preview) {
        int w = width(preview);
        drawBackground(g, 0, 0, w, height(preview));
        for (int i = 0; i < lines.size(); i++) {
            String s = lines.get(i);
            drawText(g, s, alignX(w, Gfx.textWidth(s), PAD_X), PAD_Y + i * LINE);
        }
    }
}
