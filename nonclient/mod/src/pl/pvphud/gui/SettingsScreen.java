package pl.pvphud.gui;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1074;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_437;
import pl.pvphud.Config;
import pl.pvphud.compat.BaseScreen;
import pl.pvphud.compat.Gfx;
import pl.pvphud.module.HudModule;
import pl.pvphud.module.Module;
import pl.pvphud.module.Modules;
import pl.pvphud.setting.ActionSetting;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.ChoiceSetting;
import pl.pvphud.setting.ColorSetting;
import pl.pvphud.setting.Setting;
import pl.pvphud.setting.SliderSetting;

public class SettingsScreen extends BaseScreen {
   private static final int HEADER = 34;
   private static final int FOOTER = 28;
   private static final int ROW = 20;
   private static final int SECTION = 16;
   private static final int CONTROL_W = 118;
   private static final int PREVIEW_MAX_H = 70;
   private final Module module;
   private final class_437 parent;
   private final List<Object> rows = new ArrayList<>();
   private double scroll;
   private double targetScroll;
   private SliderSetting dragging;
   private int px;
   private int py;
   private int pw;
   private int ph;
   private MenuFrame frame;
   private int cx;
   private int cy;
   private int cw;
   private int ch;

   public SettingsScreen(Module module, class_437 parent) {
      super(module.name());
      this.module = module;
      this.parent = parent;

      for (Setting.Section section : Setting.Section.values()) {
         boolean header = false;

         for (Setting<?> s : module.settings()) {
            if (s.section == section) {
               if (!header) {
                  this.rows.add(section);
                  header = true;
               }

               this.rows.add(s);
            }
         }
      }
   }

   @Override
   protected boolean blurBackground() {
      return MenuFrame.blur();
   }

   private boolean general() {
      return this.module == Modules.GENERAL;
   }

   private int tab() {
      return this.general() ? 1 : 0;
   }

   protected void method_25426() {
      this.frame = new MenuFrame(this.field_22789, this.field_22790);
      this.pw = this.frame.w;
      this.px = this.frame.x;
      this.py = this.frame.bodyY() - 2;
      this.ph = this.frame.y + this.frame.h - this.py;
      this.cx = this.px + 10;
      this.cy = this.py + 34 + 4;
      this.cw = this.pw - 20;
      this.ch = this.ph - 34 - 4 - 28;
   }

   private int boxHeight() {
      int own = this.module.previewHeight();
      return own > 0 ? own : (this.module instanceof HudModule ? 70 : 0);
   }

   private int previewHeight() {
      int b = this.boxHeight();
      return b > 0 ? b + 8 : 0;
   }

   private int contentHeight() {
      int h = this.previewHeight();

      for (Object r : this.rows) {
         h += r instanceof Setting.Section ? 16 : 20;
      }

      return h;
   }

   private double maxScroll() {
      return Math.max(0, this.contentHeight() - this.ch);
   }

   private int controlX() {
      return this.cx + this.cw - 10 - 118;
   }

   @Override
   protected void draw(Gfx g, int mx, int my, float delta) {
      Draw.frame();
      this.scroll = this.scroll + (this.targetScroll - this.scroll) * 0.4;
      if (Math.abs(this.scroll - this.targetScroll) < 0.5) {
         this.scroll = this.targetScroll;
      }

      this.frame.draw(g, this.tab(), mx, my);
      if (!this.general()) {
         boolean hb = Draw.inside(mx, my, this.px + 8, this.py + 9, 16, 16);
         Draw.rect(g, this.px + 8, this.py + 9, 16, 16, 2, hb ? -13486009 : -14276043);
         Draw.centered(g, "‹", this.px + 16, this.py + 13, -1, false);
      }

      g.icon(this.module.id, this.general() ? this.px + 12 : this.px + 30, this.py + 9, 16, -1);
      int titleMax = this.pw - 50 - 70;
      g.text(
         class_2561.method_43470(Gfx.trim(this.module.name().getString(), titleMax)).method_27692(class_124.field_1067), this.px + 50, this.py + 8, -1, false
      );
      g.push();
      g.translate(this.px + 50, this.py + 20);
      g.scale(0.85F);
      g.text(Gfx.trim(this.module.description().getString(), (int)(titleMax / 0.85F)), 0, 0, -4735544, false);
      g.pop();
      if (!this.general()) {
         class_2561 state = class_2561.method_43471(this.module.isEnabled() ? "pvphud.enabled_short" : "pvphud.disabled_short");
         int swX = this.px + this.pw - 12 - 20;
         Draw.toggle(g, swX, this.py + 12, this.module, this.module.isEnabled());
         g.text(state, swX - 5 - Gfx.textWidth(state), this.py + 13, -4735544, false);
      }

      g.fill(this.px + 1, this.py + 34, this.px + this.pw - 1, this.py + 34 + 1, -14012872);
      g.scissor(this.cx, this.cy, this.cx + this.cw, this.cy + this.ch);
      int y = this.cy - (int)Math.round(this.scroll);
      if (this.previewHeight() > 0) {
         this.drawPreview(g, y);
         y += this.previewHeight();
      }

      if (this.rows.isEmpty()) {
         Draw.centered(g, class_1074.method_4662("pvphud.no_settings", new Object[0]), this.cx + this.cw / 2, this.cy + this.ch / 2 - 4, -4735544, false);
      }

      for (Object r : this.rows) {
         if (r instanceof Setting.Section section) {
            class_2561 t = class_2561.method_43471("pvphud.section." + section.name().toLowerCase()).method_27692(class_124.field_1067);
            g.push();
            g.translate(this.cx + 4, y + 5);
            g.scale(0.85F);
            g.text(t, 0, 0, Theme.ACCENT, false);
            g.pop();
            y += 16;
         } else {
            Setting<?> s = (Setting<?>)r;
            boolean hover = Draw.inside(mx, my, this.cx, y, this.cw, 20) && Draw.inside(mx, my, this.cx, this.cy, this.cw, this.ch);
            if (hover) {
               Draw.rect(g, this.cx, y, this.cw - 4, 20, 2, 318767103);
            }

            g.text(Gfx.trim(s.name().getString(), this.controlX() - this.cx - 16), this.cx + 6, y + 6, -1, false);
            this.drawControl(g, s, this.controlX(), y, mx, my);
            y += 20;
         }
      }

      g.noScissor();
      if (this.maxScroll() > 0.0) {
         int barH = Math.max(20, this.ch * this.ch / this.contentHeight());
         int barY = this.cy + (int)Math.round((this.ch - barH) * (this.scroll / this.maxScroll()));
         Draw.rect(g, this.cx + this.cw - 3, this.cy, 3, this.ch, 1, 822083583);
         Draw.rect(g, this.cx + this.cw - 3, barY, 3, barH, 1, Theme.ACCENT);
      }

      int fy = this.py + this.ph - 28;
      g.fill(this.px + 1, fy, this.px + this.pw - 1, fy + 1, -14012872);
      int by = fy + 6;
      Draw.button(g, this.px + 10, by, 70, 16, class_2561.method_43471("pvphud.reset"), Draw.inside(mx, my, this.px + 10, by, 70, 16), false);
      Draw.button(g, this.px + this.pw - 70, by, 60, 16, class_2561.method_43471("gui.done"), Draw.inside(mx, my, this.px + this.pw - 70, by, 60, 16), true);
   }

   private void drawPreview(Gfx g, int y) {
      int boxH = this.boxHeight();
      Draw.rect(g, this.cx, y, this.cw - 6, boxH, 2, -16118768);

      for (int gx = 0; gx < this.cw - 6; gx += 8) {
         for (int gy = 0; gy < boxH; gy += 8) {
            if ((gx + gy) / 8 % 2 == 0) {
               g.fill(this.cx + gx, y + gy, Math.min(this.cx + gx + 8, this.cx + this.cw - 6), Math.min(y + gy + 8, y + boxH), 218103807);
            }
         }
      }

      g.text(class_2561.method_43471("pvphud.preview"), this.cx + 5, y + 4, -8551279, false);
      if (this.module instanceof HudModule hud && this.module.previewHeight() <= 0) {
         if (!hud.isEnabled()) {
            Draw.centered(g, class_1074.method_4662("pvphud.preview_disabled", new Object[0]), this.cx + (this.cw - 6) / 2, y + boxH / 2 - 4, -8551279, false);
         } else {
            hud.prepare(true);
            if (hud.visible(true)) {
               float s = hud.scale.f();
               int w = hud.width(true);
               int h = hud.height(true);
               float fit = Math.min(1.0F, Math.min((this.cw - 26) / (w * s), (boxH - 16) / (h * s)));
               float total = s * fit;
               g.push();
               g.translate(this.cx + (this.cw - 6) / 2.0F - w * total / 2.0F, y + 8 + (boxH - 8) / 2.0F - h * total / 2.0F);
               g.scale(total);
               hud.render(g, true);
               g.pop();
            }
         }
      } else {
         this.module.renderPreview(g, this.cx + (this.cw - 6) / 2, y + boxH / 2 + 4);
      }
   }

   private void drawControl(Gfx g, Setting<?> s, int x, int y, int mx, int my) {
      if (s instanceof BoolSetting b) {
         Draw.toggle(g, x + 118 - 20, y + 5, b, b.on());
      } else if (s instanceof ActionSetting a) {
         Draw.button(g, x, y + 3, 118, 14, a.label(), Draw.inside(mx, my, x, y + 3, 118, 14), true);
      } else if (s instanceof SliderSetting sl) {
         int trackW = 80;
         float f = (float)sl.fraction();
         Draw.rect(g, x, y + 8, trackW, 4, 2, -13749441);
         Draw.rect(g, x, y + 8, Math.max(4, Math.round(trackW * f)), 4, 2, Theme.ACCENT);
         int knobX = x + Math.round((trackW - 6) * f);
         boolean hk = sl == this.dragging || Draw.inside(mx, my, x - 2, y + 2, trackW + 4, 16);
         Draw.rect(g, knobX, y + 5, 6, 10, 2, hk ? -1 : -2235670);
         String v = sl.display();
         g.text(v, x + 118 - Gfx.textWidth(v), y + 6, -4735544, false);
      } else if (s instanceof ChoiceSetting c) {
         boolean hover = Draw.inside(mx, my, x, y + 3, 118, 14);
         Draw.panel(g, x, y + 3, 118, 14, 2, -15987182, hover ? Theme.ACCENT : -14012872);
         g.text("‹", x + 5, y + 6, -4735544, false);
         g.text("›", x + 118 - 8, y + 6, -4735544, false);
         Draw.centered(g, Gfx.trim(c.label().getString(), 96), x + 59, y + 6, -1, false);
      } else if (s instanceof ColorSetting col) {
         int[] p = ColorSetting.PALETTE;

         for (int i = 0; i < p.length; i++) {
            int sx = x + i * 10;
            int sy = y + 6;
            boolean sel = col.get() == p[i];
            boolean hover = Draw.inside(mx, my, sx, sy, 9, 9);
            if (sel || hover) {
               Draw.outline(g, sx - 1, sy - 1, 10, 10, sel ? -1 : -6511954);
            }

            g.fill(sx, sy, sx + 8, sy + 8, 0xFF000000 | p[i]);
         }
      }
   }

   @Override
   protected boolean onClick(double mx, double my, int button) {
      if (this.frame.click(mx, my, this.tab(), this)) {
         return true;
      } else if (!this.general() && Draw.inside(mx, my, this.px + 8, this.py + 9, 16, 16)) {
         this.back();
         return true;
      } else if (!this.general() && Draw.inside(mx, my, this.px + this.pw - 34, this.py + 9, 26, 16)) {
         this.module.toggle();
         return true;
      } else {
         int by = this.py + this.ph - 28 + 6;
         if (Draw.inside(mx, my, this.px + 10, by, 70, 16)) {
            this.module.resetSettings();
            if (this.module instanceof HudModule hud) {
               hud.resetPosition();
            }

            return true;
         } else if (Draw.inside(mx, my, this.px + this.pw - 70, by, 60, 16)) {
            this.back();
            return true;
         } else if (!Draw.inside(mx, my, this.cx, this.cy, this.cw, this.ch)) {
            return false;
         } else {
            int y = this.cy - (int)Math.round(this.scroll) + this.previewHeight();

            for (Object r : this.rows) {
               int h = r instanceof Setting.Section ? 16 : 20;
               if (r instanceof Setting<?> s && my >= y && my < y + h) {
                  return this.clickControl(s, this.controlX(), y, mx, my, button);
               }

               y += h;
            }

            return false;
         }
      }
   }

   private boolean clickControl(Setting<?> s, int x, int y, double mx, double my, int button) {
      if (s instanceof BoolSetting b) {
         b.toggle();
         return true;
      } else if (s instanceof ActionSetting a) {
         if (Draw.inside(mx, my, x, y + 3, 118, 14)) {
            a.run();
         }

         return true;
      } else if (s instanceof SliderSetting sl) {
         int trackW = 80;
         if (Draw.inside(mx, my, x - 3, y, trackW + 6, 20)) {
            this.dragging = sl;
            sl.setFraction((mx - x - 3.0) / (trackW - 6));
         }

         return true;
      } else if (!(s instanceof ChoiceSetting c)) {
         if (s instanceof ColorSetting col) {
            int[] p = ColorSetting.PALETTE;

            for (int i = 0; i < p.length; i++) {
               if (Draw.inside(mx, my, x + i * 10 - 1, y + 5, 10, 10)) {
                  col.set(p[i]);
               }
            }

            return true;
         } else {
            return false;
         }
      } else {
         if (Draw.inside(mx, my, x, y + 3, 118, 14)) {
            if (button != 1 && !(mx < x + 14)) {
               c.next();
            } else {
               c.previous();
            }
         }

         return true;
      }
   }

   @Override
   protected boolean onDrag(double mx, double my, int button) {
      if (this.dragging != null) {
         int trackW = 80;
         this.dragging.setFraction((mx - this.controlX() - 3.0) / (trackW - 6));
         return true;
      } else {
         return false;
      }
   }

   @Override
   protected boolean onRelease(double mx, double my, int button) {
      if (this.dragging != null) {
         this.dragging = null;
         return true;
      } else {
         return false;
      }
   }

   @Override
   protected boolean onScroll(double mx, double my, double amount) {
      this.targetScroll = Math.max(0.0, Math.min(this.maxScroll(), this.targetScroll - amount * 20.0));
      return true;
   }

   @Override
   protected boolean onKey(int key, int mods) {
      if (key == 256) {
         this.back();
         return true;
      } else {
         return false;
      }
   }

   private void back() {
      open(this.parent);
   }

   @Override
   protected void onClosed() {
      Config.save();
   }
}
