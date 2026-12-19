package pl.pvphud.modules;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1304;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_310;
import net.minecraft.class_746;
import pl.pvphud.compat.Gfx;
import pl.pvphud.module.Category;
import pl.pvphud.module.HudModule;
import pl.pvphud.module.Pos;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.ChoiceSetting;
import pl.pvphud.setting.Setting;

public class ArmorModule extends HudModule {
   private static final class_1304[] SLOTS = new class_1304[]{
      class_1304.field_6169, class_1304.field_6174, class_1304.field_6172, class_1304.field_6166, class_1304.field_6173, class_1304.field_6171
   };
   private final BoolSetting hand = this.add(new BoolSetting("show_hand", Setting.Section.GENERAL, true));
   private final BoolSetting offhand = this.add(new BoolSetting("show_offhand", Setting.Section.GENERAL, false));
   private final ChoiceSetting durability = this.add(new ChoiceSetting("durability", Setting.Section.GENERAL, 0, "number", "percent", "hidden"));
   private final ChoiceSetting layout = this.add(new ChoiceSetting("layout", Setting.Section.GENERAL, 0, "vertical", "horizontal"));
   private final List<class_1799> items = new ArrayList<>();
   private class_1799[] preview;

   public ArmorModule() {
      super("armor", Category.HUD, class_1802.field_8058, true, Pos.bottomRight(2, 2));
   }

   private class_1799[] previewItems() {
      if (this.preview == null) {
         this.preview = new class_1799[]{
            new class_1799(class_1802.field_8805),
            new class_1799(class_1802.field_8058),
            new class_1799(class_1802.field_8348),
            new class_1799(class_1802.field_8285),
            new class_1799(class_1802.field_8802),
            new class_1799(class_1802.field_8463, 12)
         };
      }

      return this.preview;
   }

   @Override
   public void prepare(boolean preview) {
      this.items.clear();
      class_746 p = class_310.method_1551().field_1724;

      for (int i = 0; i < SLOTS.length; i++) {
         if ((i != 4 || this.hand.on()) && (i != 5 || this.offhand.on())) {
            class_1799 s = p != null ? p.method_6118(SLOTS[i]) : class_1799.field_8037;
            if (s.method_7960() && preview) {
               s = this.previewItems()[i];
            }

            if (!s.method_7960()) {
               this.items.add(s);
            }
         }
      }
   }

   @Override
   public boolean visible(boolean preview) {
      return !this.items.isEmpty();
   }

   private boolean vertical() {
      return this.layout.is("vertical");
   }

   private int textWidth() {
      return this.durability.is("hidden") ? 0 : Gfx.textWidth(this.durability.is("percent") ? "100%" : "0000") + 3;
   }

   @Override
   public int width(boolean preview) {
      return this.vertical() ? 19 + this.textWidth() + 3 : 3 + Math.max(1, this.items.size()) * 18 - 2 + 3;
   }

   @Override
   public int height(boolean preview) {
      return this.vertical() ? 3 + Math.max(1, this.items.size()) * 18 - 2 + 3 : 19 + (this.durability.is("hidden") ? 0 : 7) + 3;
   }

   @Override
   public void render(Gfx g, boolean preview) {
      int w = this.width(preview);
      this.drawBackground(g, 0, 0, w, this.height(preview));
      boolean right = this.align() == 2 && this.vertical();

      for (int i = 0; i < this.items.size(); i++) {
         class_1799 s = this.items.get(i);
         int x = this.vertical() ? (right ? w - 3 - 16 : 3) : 3 + i * 18;
         int y = this.vertical() ? 3 + i * 18 : 3;
         g.item(s, x, y);
         String text = this.label(s);
         if (text != null) {
            int color = this.color(s);
            if (this.vertical()) {
               this.drawText(g, text, right ? x - 3 - Gfx.textWidth(text) : x + 19, y + 4, color);
            } else {
               g.push();
               g.translate(x + 8, y + 17);
               g.scale(0.6F);
               this.drawText(g, text, -Gfx.textWidth(text) / 2, 0, color);
               g.pop();
            }
         }
      }
   }

   private String label(class_1799 s) {
      if (this.durability.is("hidden")) {
         return null;
      } else if (s.method_7963()) {
         int left = s.method_7936() - s.method_7919();
         return this.durability.is("percent") ? Math.round(left * 100.0F / s.method_7936()) + "%" : String.valueOf(left);
      } else {
         return s.method_7947() > 1 ? String.valueOf(s.method_7947()) : null;
      }
   }

   private int color(class_1799 s) {
      if (s.method_7963()) {
         float part = (float)(s.method_7936() - s.method_7919()) / s.method_7936();
         if (part < 0.1F) {
            return -43691;
         }

         if (part < 0.25F) {
            return -22016;
         }
      }

      return -1;
   }
}
