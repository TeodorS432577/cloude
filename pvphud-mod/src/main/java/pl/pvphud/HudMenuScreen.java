package pl.pvphud;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.screen.ScreenTexts;
import net.minecraft.text.Text;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;

/** Menu pod prawym Shiftem: włączanie modułów i przeciąganie elementów HUD-a myszką. */
public class HudMenuScreen extends Screen {
    private static final int BUTTON_W = 130;
    private static final int BUTTON_H = 20;
    private static final int SPACING = 4;

    private HudElement dragging;
    private int dragOffsetX;
    private int dragOffsetY;
    private int titleY;

    public HudMenuScreen() {
        super(Text.translatable("pvphud.menu.title"));
    }

    private record Entry(Supplier<Text> label, Consumer<ButtonWidget> action) {
    }

    @Override
    protected void init() {
        HudConfig cfg = HudConfig.get();
        List<Entry> entries = new ArrayList<>();

        for (HudElement e : HudElements.ALL) {
            HudConfig.Element ec = cfg.element(e);
            entries.add(new Entry(() -> onOff(e.name(), ec.enabled), b -> ec.enabled = !ec.enabled));
        }
        entries.add(new Entry(() -> onOff(Text.translatable("pvphud.option.toggle_sprint"), cfg.toggleSprint),
                b -> cfg.toggleSprint = !cfg.toggleSprint));
        entries.add(new Entry(() -> onOff(Text.translatable("pvphud.option.background"), cfg.background),
                b -> cfg.background = !cfg.background));
        entries.add(new Entry(() -> Text.translatable("pvphud.toggle", Text.translatable("pvphud.option.color"),
                Text.literal("■■■").styled(s -> s.withColor(cfg.textColor() & 0xFFFFFF))),
                b -> cfg.colorIndex = (cfg.colorIndex + 1) % HudConfig.COLORS.length));
        entries.add(new Entry(() -> Text.translatable("pvphud.option.reset"), b -> cfg.resetPositions()));
        entries.add(new Entry(() -> ScreenTexts.DONE, b -> close()));

        int rows = (entries.size() + 1) / 2;
        int totalH = rows * (BUTTON_H + SPACING) - SPACING;
        int left = width / 2 - BUTTON_W - SPACING / 2;
        int top = Math.max(32, height / 2 - totalH / 2 + 10);
        titleY = top - 24;

        for (int i = 0; i < entries.size(); i++) {
            Entry en = entries.get(i);
            int bx = left + (i % 2) * (BUTTON_W + SPACING);
            int by = top + (i / 2) * (BUTTON_H + SPACING);
            addDrawableChild(ButtonWidget.builder(en.label().get(), b -> {
                en.action().accept(b);
                b.setMessage(en.label().get());
            }).dimensions(bx, by, BUTTON_W, BUTTON_H).build());
        }
    }

    private static Text onOff(Text name, boolean on) {
        return Text.translatable("pvphud.toggle", name,
                Text.translatable(on ? "pvphud.on" : "pvphud.off").styled(s -> s.withColor(on ? 0x55FF55 : 0xFF5555)));
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // bez rozmycia, żeby było widać grę i HUD
        ctx.fill(0, 0, width, height, 0x55000000);
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        ctx.drawCenteredTextWithShadow(textRenderer, title, width / 2, titleY, 0xFFFFFFFF);
        ctx.drawCenteredTextWithShadow(textRenderer, Text.translatable("pvphud.menu.hint"), width / 2, titleY + 11, 0xFFAAAAAA);

        HudConfig cfg = HudConfig.get();
        for (HudElement e : HudElements.ALL) {
            HudConfig.Element ec = cfg.element(e);
            if (!ec.enabled) continue;
            int w = e.width(client, true);
            int h = e.height(client, true);
            int x = e.screenX(ec, width, w);
            int y = e.screenY(ec, height, h);
            e.render(ctx, client, x, y, true);
            boolean hover = e == dragging || (dragging == null && inside(mouseX, mouseY, x, y, w, h));
            ctx.drawBorder(x - 1, y - 1, w + 2, h + 2, hover ? 0xFFFFFFFF : 0x80FFFFFF);
        }
    }

    private static boolean inside(double mx, double my, int x, int y, int w, int h) {
        return mx >= x && mx < x + w && my >= y && my < y + h;
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            HudConfig cfg = HudConfig.get();
            // od końca listy, bo ostatni element jest rysowany na wierzchu
            for (int i = HudElements.ALL.size() - 1; i >= 0; i--) {
                HudElement e = HudElements.ALL.get(i);
                HudConfig.Element ec = cfg.element(e);
                if (!ec.enabled) continue;
                int w = e.width(client, true);
                int h = e.height(client, true);
                int x = e.screenX(ec, width, w);
                int y = e.screenY(ec, height, h);
                if (inside(mouseX, mouseY, x, y, w, h)) {
                    dragging = e;
                    dragOffsetX = (int) mouseX - x;
                    dragOffsetY = (int) mouseY - y;
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (dragging != null) {
            int w = dragging.width(client, true);
            int h = dragging.height(client, true);
            dragging.moveTo(HudConfig.get().element(dragging),
                    (int) mouseX - dragOffsetX, (int) mouseY - dragOffsetY, width, height, w, h);
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (dragging != null && button == 0) {
            dragging = null;
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (PvpHudClient.menuKey.matchesKey(keyCode, scanCode)) {
            close();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void removed() {
        HudConfig.get().save();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }
}
