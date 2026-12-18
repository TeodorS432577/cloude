package pl.pvphud.compat;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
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
    public boolean mouseClicked(Click click, boolean doubled) {
        return onClick(click.x(), click.y(), click.button()) || super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseReleased(Click click) {
        return onRelease(click.x(), click.y(), click.button()) || super.mouseReleased(click);
    }

    @Override
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        return onDrag(click.x(), click.y(), click.button()) || super.mouseDragged(click, deltaX, deltaY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        return onScroll(mouseX, mouseY, vertical) || super.mouseScrolled(mouseX, mouseY, horizontal, vertical);
    }

    @Override
    public boolean keyPressed(KeyInput input) {
        return onKey(input.key(), input.modifiers()) || super.keyPressed(input);
    }

    @Override
    public boolean charTyped(CharInput input) {
        String s = input.asString();
        boolean handled = false;
        for (int i = 0; i < s.length(); i++) handled |= onChar(s.charAt(i));
        return handled || super.charTyped(input);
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
