package pl.pvphud.gui;

import net.minecraft.client.resource.language.I18n;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import pl.pvphud.Config;
import pl.pvphud.PvpHudClient;
import pl.pvphud.compat.BaseScreen;
import pl.pvphud.compat.Compat;
import pl.pvphud.compat.Gfx;
import pl.pvphud.module.HudModule;

import java.util.List;

/** Edytor HUD (prawy Shift): przeciąganie, skalowanie kółkiem, przyciąganie do środka ekranu. */
public class EditorScreen extends BaseScreen {
    private static final int SNAP = 4;
    private static final int BUTTON_W = 120;
    private static final int BUTTON_H = 22;

    private HudModule dragging;
    private int offX, offY;
    private boolean snapX, snapY;

    public EditorScreen() {
        super(Text.translatable("pvphud.editor.title"));
    }

    private int buttonX() {
        return width / 2 - BUTTON_W / 2;
    }

    private int buttonY() {
        return height / 2 - BUTTON_H / 2;
    }

    @Override
    protected void draw(Gfx g, int mx, int my, float delta) {
        Draw.frame();
        g.fill(0, 0, width, height, 0x50000000);

        List<HudRenderer.Placed> placed = HudRenderer.layout(width, height, true);
        HudRenderer.Placed hovered = dragging == null ? topAt(placed, mx, my) : null;

        if (dragging != null) {
            if (snapX) g.fill(width / 2, 0, width / 2 + 1, height, Theme.ACCENT);
            if (snapY) g.fill(0, height / 2, width, height / 2 + 1, Theme.ACCENT);
        }

        for (HudRenderer.Placed p : placed) {
            HudRenderer.draw(g, p, true);
            boolean active = p.module() == dragging || p == hovered;
            Draw.outline(g, p.x() - 1, p.y() - 1, p.w() + 2, p.h() + 2, active ? Theme.ACCENT : 0x70FFFFFF);
        }

        // przycisk "Moduły" na środku
        boolean hb = dragging == null && Draw.inside(mx, my, buttonX(), buttonY(), BUTTON_W, BUTTON_H);
        Draw.rect(g, buttonX() - 1, buttonY() - 1, BUTTON_W + 2, BUTTON_H + 2, 5, 0x60000000);
        Draw.rect(g, buttonX(), buttonY(), BUTTON_W, BUTTON_H, 4, hb ? Theme.ACCENT_HOVER : Theme.ACCENT);
        Draw.centered(g, Text.translatable("pvphud.modules").formatted(Formatting.BOLD), width / 2, buttonY() + 7, Theme.TEXT, true);
        String hint = I18n.translate("pvphud.editor.hint");
        int hw = Gfx.textWidth(hint) + 12;
        Draw.rect(g, width / 2 - hw / 2, buttonY() + BUTTON_H + 6, hw, 14, 3, 0x90000000);
        Draw.centered(g, hint, width / 2, buttonY() + BUTTON_H + 9, Theme.TEXT_DIM, false);

        // podpis nad wskazanym modułem
        HudRenderer.Placed label = dragging != null ? find(placed, dragging) : hovered;
        if (label != null) {
            String name = label.module().name().getString() + "  " + Math.round(label.module().scale.get() * 100) + "%";
            int lw = Gfx.textWidth(name) + 8;
            int lx = Math.max(2, Math.min(width - lw - 2, label.x()));
            int ly = label.y() - 14 >= 0 ? label.y() - 14 : label.y() + label.h() + 3;
            Draw.rect(g, lx, ly, lw, 12, 3, Theme.ACCENT);
            g.text(name, lx + 4, ly + 2, Theme.TEXT, false);
        }
    }

    private static HudRenderer.Placed topAt(List<HudRenderer.Placed> placed, double mx, double my) {
        for (int i = placed.size() - 1; i >= 0; i--) {
            HudRenderer.Placed p = placed.get(i);
            if (Draw.inside(mx, my, p.x(), p.y(), p.w(), p.h())) return p;
        }
        return null;
    }

    private static HudRenderer.Placed find(List<HudRenderer.Placed> placed, HudModule m) {
        for (HudRenderer.Placed p : placed) if (p.module() == m) return p;
        return null;
    }

    @Override
    protected boolean onClick(double mx, double my, int button) {
        HudRenderer.Placed p = topAt(HudRenderer.layout(width, height, true), mx, my);
        if (p != null) {
            if (button == 0) {
                dragging = p.module();
                offX = (int) mx - p.x();
                offY = (int) my - p.y();
            } else if (button == 1) {
                open(new SettingsScreen(p.module(), this));
            }
            return true;
        }
        if (button == 0 && Draw.inside(mx, my, buttonX(), buttonY(), BUTTON_W, BUTTON_H)) {
            open(new ModsScreen());
            return true;
        }
        return false;
    }

    @Override
    protected boolean onDrag(double mx, double my, int button) {
        if (dragging == null) return false;
        HudRenderer.Placed p = HudRenderer.place(dragging, width, height, true);
        int x = (int) mx - offX;
        int y = (int) my - offY;
        snapX = Math.abs(x + p.w() / 2 - width / 2) <= SNAP;
        snapY = Math.abs(y + p.h() / 2 - height / 2) <= SNAP;
        if (snapX) x = width / 2 - p.w() / 2;
        if (snapY) y = height / 2 - p.h() / 2;
        HudRenderer.moveTo(dragging, x, y, p.w(), p.h(), width, height);
        return true;
    }

    @Override
    protected boolean onRelease(double mx, double my, int button) {
        if (dragging != null) {
            dragging = null;
            snapX = snapY = false;
            return true;
        }
        return false;
    }

    @Override
    protected boolean onScroll(double mx, double my, double amount) {
        HudRenderer.Placed p = topAt(HudRenderer.layout(width, height, true), mx, my);
        if (p == null) return false;
        p.module().scale.set(p.module().scale.get() + (amount > 0 ? 0.05 : -0.05));
        return true;
    }

    @Override
    protected boolean onKey(int key, int mods) {
        if (Compat.matches(PvpHudClient.menuKey, key)) {
            close();
            return true;
        }
        return false;
    }

    @Override
    protected void onClosed() {
        Config.save();
    }
}
