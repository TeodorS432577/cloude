package pl.pvphud.module;

import net.minecraft.text.Text;

public enum Category {
    HUD, PVP, VISUAL;

    public Text title() {
        return Text.translatable("pvphud.category." + name().toLowerCase());
    }
}
