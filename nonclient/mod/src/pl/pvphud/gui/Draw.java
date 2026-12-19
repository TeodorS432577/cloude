package pl.pvphud.gui;

import java.util.IdentityHashMap;
import java.util.Map;
import net.minecraft.class_156;
import net.minecraft.class_2561;
import pl.pvphud.compat.Gfx;
import pl.pvphud.module.Modules;

public final class Draw {
   private static final Map<Object, float[]> ANIM = new IdentityHashMap<>();
   private static long lastFrame = class_156.method_648();
   private static float frameStep;

   private Draw() {
   }

   public static void frame() {
      int accent = Modules.GENERAL.accent.argb();
      Theme.ACCENT = accent;
      Theme.ACCENT_HOVER = lerp(accent, -1, 0.2F);
      long now = class_156.method_648();
      frameStep = Math.min(1.0F, (float)(now - lastFrame) / 1.0E9F * 14.0F);
      lastFrame = now;
   }

   public static float anim(Object key, boolean target) {
      float[] v = ANIM.computeIfAbsent(key, k -> new float[]{target ? 1.0F : 0.0F});
      v[0] += ((target ? 1.0F : 0.0F) - v[0]) * frameStep;
      return v[0];
   }

   public static void rect(Gfx g, int x, int y, int w, int h, int r, int color) {
      r = Math.min(r, Math.min(w, h) / 2);
      if (r <= 0) {
         g.fill(x, y, x + w, y + h, color);
      } else {
         g.fill(x, y + r, x + w, y + h - r, color);

         for (int i = 0; i < r; i++) {
            double d = r - i - 0.5;
            int inset = (int)Math.round(r - Math.sqrt(r * r - d * d));
            g.fill(x + inset, y + i, x + w - inset, y + i + 1, color);
            g.fill(x + inset, y + h - i - 1, x + w - inset, y + h - i, color);
         }
      }
   }

   public static void panel(Gfx g, int x, int y, int w, int h, int r, int fill, int border) {
      rect(g, x, y, w, h, r, border);
      rect(g, x + 1, y + 1, w - 2, h - 2, Math.max(0, r - 1), fill);
   }

   public static void outline(Gfx g, int x, int y, int w, int h, int color) {
      g.fill(x, y, x + w, y + 1, color);
      g.fill(x, y + h - 1, x + w, y + h, color);
      g.fill(x, y + 1, x + 1, y + h - 1, color);
      g.fill(x + w - 1, y + 1, x + w, y + h - 1, color);
   }

   public static void toggle(Gfx g, int x, int y, Object key, boolean on) {
      float t = anim(key, on);
      rect(g, x, y, 20, 10, 5, lerp(-12959925, -13648015, t));
      int knob = x + 1 + Math.round(t * 10.0F);
      rect(g, knob, y + 1, 8, 8, 4, -1);
   }

   public static void button(Gfx g, int x, int y, int w, int h, class_2561 label, boolean hover, boolean primary) {
      int color = primary ? (hover ? Theme.ACCENT_HOVER : Theme.ACCENT) : (hover ? -13486009 : -14276043);
      rect(g, x, y, w, h, 2, color);
      centered(g, label, x + w / 2, y + (h - 8) / 2, -1, false);
   }

   public static void centered(Gfx g, class_2561 t, int cx, int y, int color, boolean shadow) {
      g.text(t, cx - Gfx.textWidth(t) / 2, y, color, shadow);
   }

   public static void centered(Gfx g, String s, int cx, int y, int color, boolean shadow) {
      g.text(s, cx - Gfx.textWidth(s) / 2, y, color, shadow);
   }

   public static void magnifier(Gfx g, int x, int y, int color) {
      g.fill(x + 1, y, x + 4, y + 1, color);
      g.fill(x + 1, y + 4, x + 4, y + 5, color);
      g.fill(x, y + 1, x + 1, y + 4, color);
      g.fill(x + 4, y + 1, x + 5, y + 4, color);
      g.fill(x + 4, y + 4, x + 5, y + 5, color);
      g.fill(x + 5, y + 5, x + 6, y + 6, color);
      g.fill(x + 6, y + 6, x + 7, y + 7, color);
   }

   public static void gear(Gfx g, int x, int y, int color) {
      g.fill(x + 2, y + 1, x + 5, y + 6, color);
      g.fill(x + 1, y + 2, x + 6, y + 5, color);
      g.fill(x + 3, y, x + 4, y + 7, color);
      g.fill(x, y + 3, x + 7, y + 4, color);
      g.fill(x + 3, y + 3, x + 4, y + 4, -15000026);
   }

   public static void spaced(Gfx g, String s, int x, int y, int color, boolean shadow) {
      if (!Modules.GENERAL.letterSpacing.on()) {
         g.text(s, x, y, color, shadow);
      } else {
         int cx = x;

         for (int i = 0; i < s.length(); i++) {
            String ch = String.valueOf(s.charAt(i));
            g.text(ch, cx, y, color, shadow);
            cx += Gfx.textWidth(ch) + 1;
         }
      }
   }

   public static int spacedWidth(String s) {
      if (!Modules.GENERAL.letterSpacing.on()) {
         return Gfx.textWidth(s);
      } else {
         int w = 0;

         for (int i = 0; i < s.length(); i++) {
            w += Gfx.textWidth(String.valueOf(s.charAt(i))) + 1;
         }

         return Math.max(0, w - 1);
      }
   }

   public static void spacedCentered(Gfx g, String s, float cx, float y, float scale, int color) {
      g.push();
      g.translate(cx, y);
      g.scale(scale);
      spaced(g, s, -spacedWidth(s) / 2, 0, color, false);
      g.pop();
   }

   public static boolean inside(double mx, double my, int x, int y, int w, int h) {
      return mx >= x && mx < x + w && my >= y && my < y + h;
   }

   public static int lerp(int from, int to, float t) {
      t = Math.max(0.0F, Math.min(1.0F, t));
      int a = Math.round((from >>> 24) + ((to >>> 24) - (from >>> 24)) * t);
      int r = Math.round((from >> 16 & 0xFF) + ((to >> 16 & 0xFF) - (from >> 16 & 0xFF)) * t);
      int gr = Math.round((from >> 8 & 0xFF) + ((to >> 8 & 0xFF) - (from >> 8 & 0xFF)) * t);
      int b = Math.round((from & 0xFF) + ((to & 0xFF) - (from & 0xFF)) * t);
      return a << 24 | r << 16 | gr << 8 | b;
   }

   public static int chroma(float offset) {
      float hue = ((float)(class_156.method_658() % 4000L) / 4000.0F - offset) % 1.0F;
      if (hue < 0.0F) {
         hue++;
      }

      return 0xFF000000 | hsv(hue, 0.65F, 1.0F);
   }

   private static int hsv(float h, float s, float v) {
      int i = (int)(h * 6.0F) % 6;
      float f = h * 6.0F - (int)(h * 6.0F);
      float p = v * (1.0F - s);
      float q = v * (1.0F - f * s);
      float t = v * (1.0F - (1.0F - f) * s);
      float r;
      float gg;
      float b;
      switch (i) {
         case 0:
            r = v;
            gg = t;
            b = p;
            break;
         case 1:
            r = q;
            gg = v;
            b = p;
            break;
         case 2:
            r = p;
            gg = v;
            b = t;
            break;
         case 3:
            r = p;
            gg = q;
            b = v;
            break;
         case 4:
            r = t;
            gg = p;
            b = v;
            break;
         default:
            r = v;
            gg = p;
            b = q;
      }

      return Math.round(r * 255.0F) << 16 | Math.round(gg * 255.0F) << 8 | Math.round(b * 255.0F);
   }
}
