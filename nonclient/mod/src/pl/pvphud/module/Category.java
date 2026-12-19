package pl.pvphud.module;

import net.minecraft.class_2561;

public enum Category {
   HUD,
   PVP,
   VISUAL;

   public class_2561 title() {
      return class_2561.method_43471("pvphud.category." + this.name().toLowerCase());
   }
}
