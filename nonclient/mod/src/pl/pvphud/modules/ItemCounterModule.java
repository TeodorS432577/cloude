package pl.pvphud.modules;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import net.minecraft.class_1661;
import net.minecraft.class_1792;
import net.minecraft.class_1799;
import net.minecraft.class_1802;
import net.minecraft.class_1935;
import net.minecraft.class_310;
import net.minecraft.class_746;
import pl.pvphud.compat.Gfx;
import pl.pvphud.module.Category;
import pl.pvphud.module.HudModule;
import pl.pvphud.module.Pos;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.ChoiceSetting;
import pl.pvphud.setting.Setting;

public class ItemCounterModule extends HudModule {
   private final List<ItemCounterModule.Entry> entries = new ArrayList<>();
   private final ChoiceSetting layout = this.add(new ChoiceSetting("layout", Setting.Section.GENERAL, 0, "vertical", "horizontal"));
   private final List<ItemCounterModule.Shown> shown = new ArrayList<>();

   public ItemCounterModule() {
      super("item_counter", Category.PVP, class_1802.field_8463, false, Pos.bottomRight(2, 100));
      this.entries
         .add(
            new ItemCounterModule.Entry(
               this.add(new BoolSetting("count_gapples", Setting.Section.GENERAL, true)), Set.of(class_1802.field_8463, class_1802.field_8367), 8
            )
         );
      this.entries
         .add(new ItemCounterModule.Entry(this.add(new BoolSetting("count_pearls", Setting.Section.GENERAL, true)), Set.of(class_1802.field_8634), 16));
      this.entries
         .add(
            new ItemCounterModule.Entry(
               this.add(new BoolSetting("count_arrows", Setting.Section.GENERAL, true)),
               Set.of(class_1802.field_8107, class_1802.field_8236, class_1802.field_8087),
               64
            )
         );
      this.entries
         .add(new ItemCounterModule.Entry(this.add(new BoolSetting("count_totems", Setting.Section.GENERAL, false)), Set.of(class_1802.field_8288), 2));
   }

   @Override
   public void prepare(boolean preview) {
      this.shown.clear();
      class_746 p = class_310.method_1551().field_1724;

      for (ItemCounterModule.Entry e : this.entries) {
         if (e.setting().on()) {
            int count = 0;
            if (p != null) {
               class_1661 inv = p.method_31548();

               for (int i = 0; i < inv.method_5439(); i++) {
                  class_1799 s = inv.method_5438(i);
                  if (e.items().contains(s.method_7909())) {
                     count += s.method_7947();
                  }
               }
            }

            if (count == 0 && preview) {
               count = e.previewCount();
            }

            if (count > 0) {
               this.shown.add(new ItemCounterModule.Shown(new class_1799((class_1935)e.items().iterator().next()), count));
            }
         }
      }
   }

   @Override
   public boolean visible(boolean preview) {
      return !this.shown.isEmpty();
   }

   private boolean vertical() {
      return this.layout.is("vertical");
   }

   private int entryWidth(ItemCounterModule.Shown s) {
      return 18 + Gfx.textWidth(String.valueOf(s.count()));
   }

   @Override
   public int width(boolean preview) {
      if (this.vertical()) {
         int w = 0;

         for (ItemCounterModule.Shown s : this.shown) {
            w = Math.max(w, this.entryWidth(s));
         }

         return 3 + w + 4;
      } else {
         int w = 0;

         for (ItemCounterModule.Shown s : this.shown) {
            w += this.entryWidth(s) + 6;
         }

         return 3 + w - 6 + 4;
      }
   }

   @Override
   public int height(boolean preview) {
      return this.vertical() ? 3 + Math.max(1, this.shown.size()) * 18 - 2 + 3 : 22;
   }

   @Override
   public void render(Gfx g, boolean preview) {
      int w = this.width(preview);
      this.drawBackground(g, 0, 0, w, this.height(preview));
      boolean right = this.align() == 2 && this.vertical();
      int x = 3;
      int y = 3;

      for (ItemCounterModule.Shown s : this.shown) {
         String count = String.valueOf(s.count());
         if (right) {
            g.item(s.icon(), w - 4 - 16, y);
            this.drawText(g, count, w - 4 - 18 - Gfx.textWidth(count), y + 4);
         } else {
            g.item(s.icon(), x, y);
            this.drawText(g, count, x + 18, y + 4);
         }

         if (this.vertical()) {
            y += 18;
         } else {
            x += this.entryWidth(s) + 6;
         }
      }
   }

   private record Entry(BoolSetting setting, Set<class_1792> items, int previewCount) {
   }

   private record Shown(class_1799 icon, int count) {
   }
}
