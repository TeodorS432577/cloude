package pl.pvphud.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.resource.language.I18n;
import net.minecraft.item.Items;
import pl.pvphud.compat.Gfx;
import pl.pvphud.gui.Draw;
import pl.pvphud.module.Category;
import pl.pvphud.module.Pos;
import pl.pvphud.module.HudModule;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.ColorSetting;
import pl.pvphud.setting.Setting.Section;

/** W A S D, przyciski myszy z CPS i spacja; wciśnięte płynnie się podświetlają. */
public class KeystrokesModule extends HudModule {
    private static final int KEY = 22;
    private static final int GAP = 2;
    private static final int WIDTH = 3 * KEY + 2 * GAP;
    private static final int SPACE = 11;

    private final BoolSetting mouse = add(new BoolSetting("show_mouse", Section.GENERAL, true));
    private final BoolSetting mouseCps = add(new BoolSetting("show_cps", Section.GENERAL, true));
    private final BoolSetting space = add(new BoolSetting("show_space", Section.GENERAL, true));
    private final ColorSetting pressedColor = add(new ColorSetting("pressed_color", Section.STYLE, 0xFFFFFF));

    private final Object[] keys = new Object[7];

    public KeystrokesModule() {
        super("keystrokes", Category.PVP, Items.NOTE_BLOCK, true, Pos.topLeft(2, 72));
        for (int i = 0; i < keys.length; i++) keys[i] = new Object();
    }

    @Override
    public int width(boolean preview) {
        return WIDTH;
    }

    @Override
    public int height(boolean preview) {
        int h = 2 * KEY + GAP;
        if (mouse.on()) h += KEY + GAP;
        if (space.on()) h += SPACE + GAP;
        return h;
    }

    @Override
    public void render(Gfx g, boolean preview) {
        GameOptions o = MinecraftClient.getInstance().options;
        key(g, 0, KEY + GAP, 0, KEY, KEY, o.forwardKey, o.forwardKey.getBoundKeyLocalizedText().getString(), null);
        int row2 = KEY + GAP;
        key(g, 1, 0, row2, KEY, KEY, o.leftKey, o.leftKey.getBoundKeyLocalizedText().getString(), null);
        key(g, 2, KEY + GAP, row2, KEY, KEY, o.backKey, o.backKey.getBoundKeyLocalizedText().getString(), null);
        key(g, 3, 2 * (KEY + GAP), row2, KEY, KEY, o.rightKey, o.rightKey.getBoundKeyLocalizedText().getString(), null);
        int y = row2 + KEY + GAP;
        if (mouse.on()) {
            int half = (WIDTH - GAP) / 2;
            key(g, 4, 0, y, half, KEY, o.attackKey, I18n.translate("pvphud.lmb"), mouseCps.on() ? CpsModule.left() + " CPS" : null);
            key(g, 5, half + GAP, y, WIDTH - half - GAP, KEY, o.useKey, I18n.translate("pvphud.rmb"), mouseCps.on() ? CpsModule.right() + " CPS" : null);
            y += KEY + GAP;
        }
        if (space.on()) {
            float t = Draw.anim(keys[6], o.jumpKey.isPressed());
            box(g, 0, y, WIDTH, SPACE, t);
            int color = Draw.lerp(colorAt(WIDTH / 2), contrast(), t);
            g.fill(WIDTH / 2 - 14, y + SPACE / 2, WIDTH / 2 + 14, y + SPACE / 2 + 1, color);
        }
    }

    private void key(Gfx g, int index, int x, int y, int w, int h, KeyBinding binding, String label, String small) {
        float t = Draw.anim(keys[index], binding.isPressed());
        box(g, x, y, w, h, t);
        int color = Draw.lerp(colorAt(x + w / 2), contrast(), t);
        if (label.length() > 4) label = label.substring(0, 3);
        int lw = Gfx.textWidth(label);
        int ly = small == null ? y + (h - 8) / 2 : y + 4;
        g.text(label, x + (w - lw) / 2, ly, color, shadow.on() && t < 0.5f);
        if (small != null) {
            g.push();
            g.translate(x + w / 2f, y + 14);
            g.scale(0.6f);
            g.text(small, -Gfx.textWidth(small) / 2, 0, color, false);
            g.pop();
        }
    }

    private void box(Gfx g, int x, int y, int w, int h, float pressed) {
        int base = background.on() ? backgroundColor() : 0;
        int active = 0xD0000000 | pressedColor.get();
        Draw.rect(g, x, y, w, h, rounded.on() ? 3 : 0, Draw.lerp(base, active, pressed));
    }

    /** Kolor tekstu na wciśniętym klawiszu: czarny na jasnym tle, biały na ciemnym. */
    private int contrast() {
        int c = pressedColor.get();
        int lum = ((c >> 16 & 0xFF) * 299 + (c >> 8 & 0xFF) * 587 + (c & 0xFF) * 114) / 1000;
        return lum > 140 ? 0xFF000000 : 0xFFFFFFFF;
    }
}
