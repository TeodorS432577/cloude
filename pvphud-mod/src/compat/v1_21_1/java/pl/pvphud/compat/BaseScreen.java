package pl.pvphud.compat;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/**
 * Ekran z prostymi zdarzeniami (klik, przeciąganie, kółko, klawisze, znaki).
 * Ekrany moda dziedziczą po nim, więc zmiany API między wersjami są tylko tutaj.
 */
public abstract class BaseScreen extends Screen {
    protected BaseScreen(Text title) {
        super(title);
    }

    /** true = rozmyte i przyciemnione tło gry. */
    protected boolean blurBackground() {
        return false;
    }

    protected abstract void draw(Gfx g, int mouseX, int mouseY, float delta);

    protected boolean onClick(double x, double y, int button) {
        return false;
    }

    protected boolean onRelease(double x, double y, int button) {
        return false;
    }

    protected boolean onDrag(double x, double y, int button) {
        return false;
    }

    protected boolean onScroll(double x, double y, double amount) {
        return false;
    }

    protected boolean onKey(int key, int modifiers) {
        return false;
    }

    protected boolean onChar(char c) {
        return false;
    }

    protected void onClosed() {
    }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        if (blurBackground()) super.renderBackground(ctx, mouseX, mouseY, delta);
        draw(new Gfx(ctx), mouseX, mouseY, delta);
    }

    @Override
    public void renderBackground(DrawContext ctx, int mouseX, int mouseY, float delta) {
        // tło rysuje render() według blurBackground()
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return onClick(mouseX, mouseY, button) || super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        return onRelease(mouseX, mouseY, button) || super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        return onDrag(mouseX, mouseY, button) || super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        return onScroll(mouseX, mouseY, vertical) || super.mouseScrolled(mouseX, mouseY, horizontal, vertical);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return onKey(keyCode, modifiers) || super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean charTyped(char chr, int modifiers) {
        return onChar(chr) || super.charTyped(chr, modifiers);
    }

    @Override
    public void removed() {
        onClosed();
    }

    @Override
    public boolean shouldPause() {
        return false;
    }

    /** Otwiera inny ekran. */
    public static void open(Screen screen) {
        net.minecraft.client.MinecraftClient.getInstance().setScreen(screen);
    }
}
