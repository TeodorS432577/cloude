package pl.pvphud.compat;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.function.BooleanSupplier;
import net.minecraft.class_1058;
import net.minecraft.class_1291;
import net.minecraft.class_1799;
import net.minecraft.class_2561;
import net.minecraft.class_2583;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_327;
import net.minecraft.class_332;
import net.minecraft.class_6880;
import net.minecraft.class_7833;

public final class Gfx {
   private static final class_2583 SMOOTH = class_2583.field_24360.method_27704(new class_2960("pvphud", "smooth"));
   public static BooleanSupplier smoothFont = () -> false;
   private final class_332 ctx;

   public Gfx(class_332 ctx) {
      this.ctx = ctx;
   }

   private static class_327 font() {
      return class_310.method_1551().field_1772;
   }

   public int width() {
      return this.ctx.method_51421();
   }

   public int height() {
      return this.ctx.method_51443();
   }

   public float guiScale() {
      return (float)class_310.method_1551().method_22683().method_4495();
   }

   public int framebufferWidth() {
      return class_310.method_1551().method_22683().method_4489();
   }

   public int framebufferHeight() {
      return class_310.method_1551().method_22683().method_4506();
   }

   public void fill(int x1, int y1, int x2, int y2, int argb) {
      if (x2 > x1 && y2 > y1) {
         this.ctx.method_25294(x1, y1, x2, y2, argb);
      }
   }

   public void gradient(int x1, int y1, int x2, int y2, int top, int bottom) {
      if (x2 > x1 && y2 > y1) {
         this.ctx.method_25296(x1, y1, x2, y2, top, bottom);
      }
   }

   private static class_2561 styled(String s) {
      return class_2561.method_43470(s).method_10862(SMOOTH);
   }

   private static class_2561 styled(class_2561 t) {
      return t.method_27661().method_27696(SMOOTH);
   }

   public void text(String s, int x, int y, int argb, boolean shadow) {
      if (smoothFont.getAsBoolean()) {
         this.ctx.method_51439(font(), styled(s), x, y, argb, shadow);
      } else {
         this.ctx.method_51433(font(), s, x, y, argb, shadow);
      }
   }

   public void text(class_2561 t, int x, int y, int argb, boolean shadow) {
      this.ctx.method_51439(font(), smoothFont.getAsBoolean() ? styled(t) : t, x, y, argb, shadow);
   }

   public static int textWidth(String s) {
      return smoothFont.getAsBoolean() ? font().method_27525(styled(s)) : font().method_1727(s);
   }

   public static int textWidth(class_2561 t) {
      return font().method_27525(smoothFont.getAsBoolean() ? styled(t) : t);
   }

   public static String trim(String s, int maxWidth) {
      if (textWidth(s) <= maxWidth) {
         return s;
      } else {
         String t = s;

         while (!t.isEmpty() && textWidth(t + "…") > maxWidth) {
            t = t.substring(0, t.length() - 1);
         }

         return t + "…";
      }
   }

   public void item(class_1799 stack, int x, int y) {
      this.ctx.method_51427(stack, x, y);
   }

   public void effectIcon(class_6880<class_1291> effect, int x, int y, int size) {
      class_1058 sprite = class_310.method_1551().method_18505().method_18663(effect);
      this.ctx.method_25298(x, y, 0, size, size, sprite);
   }

   public void icon(String name, int x, int y, int size, int argb) {
      RenderSystem.enableBlend();
      RenderSystem.setShaderColor((argb >> 16 & 0xFF) / 255.0F, (argb >> 8 & 0xFF) / 255.0F, (argb & 0xFF) / 255.0F, (argb >>> 24) / 255.0F);
      this.ctx.method_52706(new class_2960("pvphud", "icon/" + name), x, y, size, size);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
   }

   public void push() {
      this.ctx.method_51448().method_22903();
   }

   public void pop() {
      this.ctx.method_51448().method_22909();
   }

   public void translate(float x, float y) {
      this.ctx.method_51448().method_46416(x, y, 0.0F);
   }

   public void scale(float s) {
      this.ctx.method_51448().method_22905(s, s, 1.0F);
   }

   public void rotate(float degrees) {
      this.ctx.method_51448().method_22907(class_7833.field_40718.rotationDegrees(degrees));
   }

   public void batch(Runnable drawing) {
      this.ctx.method_51741(drawing);
   }

   public void scissor(int x1, int y1, int x2, int y2) {
      this.ctx.method_44379(x1, y1, x2, y2);
   }

   public void noScissor() {
      this.ctx.method_44380();
   }
}
