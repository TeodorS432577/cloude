package pl.pvphud.compat;

import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_332;
import net.minecraft.class_437;

public abstract class BaseScreen extends class_437 {
   protected BaseScreen(class_2561 title) {
      super(title);
   }

   protected boolean blurBackground() {
      return false;
   }

   protected abstract void draw(pl.pvphud.compat.Gfx var1, int var2, int var3, float var4);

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

   public void method_25394(class_332 ctx, int mouseX, int mouseY, float delta) {
      if (this.blurBackground()) {
         super.method_25420(ctx, mouseX, mouseY, delta);
      }

      this.draw(new pl.pvphud.compat.Gfx(ctx), mouseX, mouseY, delta);
   }

   public void method_25420(class_332 ctx, int mouseX, int mouseY, float delta) {
   }

   public boolean method_25402(double mouseX, double mouseY, int button) {
      return this.onClick(mouseX, mouseY, button) || super.method_25402(mouseX, mouseY, button);
   }

   public boolean method_25406(double mouseX, double mouseY, int button) {
      return this.onRelease(mouseX, mouseY, button) || super.method_25406(mouseX, mouseY, button);
   }

   public boolean method_25403(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
      return this.onDrag(mouseX, mouseY, button) || super.method_25403(mouseX, mouseY, button, deltaX, deltaY);
   }

   public boolean method_25401(double mouseX, double mouseY, double horizontal, double vertical) {
      return this.onScroll(mouseX, mouseY, vertical) || super.method_25401(mouseX, mouseY, horizontal, vertical);
   }

   public boolean method_25404(int keyCode, int scanCode, int modifiers) {
      return this.onKey(keyCode, modifiers) || super.method_25404(keyCode, scanCode, modifiers);
   }

   public boolean method_25400(char chr, int modifiers) {
      return this.onChar(chr) || super.method_25400(chr, modifiers);
   }

   public void method_25432() {
      this.onClosed();
   }

   public boolean method_25421() {
      return false;
   }

   public static void open(class_437 screen) {
      class_310.method_1551().method_1507(screen);
   }
}
