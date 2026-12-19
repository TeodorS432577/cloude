package pl.pvphud.module;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1792;
import pl.pvphud.compat.Gfx;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.Setting;

public abstract class TextModule extends HudModule {
   private static final int PAD_X = 5;
   private static final int PAD_Y = 4;
   private static final int LINE = 10;
   private static final int MIN_WIDTH = 50;
   public final BoolSetting brackets;
   private List<String> lines = List.of();

   protected TextModule(String id, Category category, class_1792 icon, boolean defaultEnabled, Pos defaultPos, boolean defaultBrackets) {
      super(id, category, icon, defaultEnabled, defaultPos);
      this.brackets = this.add(new BoolSetting("brackets", Setting.Section.STYLE, defaultBrackets));
   }

   protected abstract List<String> lines(boolean var1);

   @Override
   public void prepare(boolean preview) {
      List<String> raw = this.lines(preview);
      if (this.brackets.on() && raw.size() == 1) {
         List<String> b = new ArrayList<>();
         b.add("[" + raw.get(0) + "]");
         this.lines = b;
      } else {
         this.lines = raw;
      }
   }

   @Override
   public boolean visible(boolean preview) {
      return !this.lines.isEmpty();
   }

   @Override
   public int width(boolean preview) {
      int w = 0;

      for (String s : this.lines) {
         w = Math.max(w, Gfx.textWidth(s));
      }

      return Math.max(this.lines.size() == 1 ? 50 : 0, w + 10);
   }

   @Override
   public int height(boolean preview) {
      return Math.max(1, this.lines.size()) * 10 + 8 - 2;
   }

   @Override
   public void render(Gfx g, boolean preview) {
      int w = this.width(preview);
      this.drawBackground(g, 0, 0, w, this.height(preview));

      for (int i = 0; i < this.lines.size(); i++) {
         String s = this.lines.get(i);
         this.drawText(g, s, this.alignX(w, Gfx.textWidth(s), 5), 4 + i * 10);
      }
   }
}
