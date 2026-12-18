package pl.pvphud.module;

import net.minecraft.client.MinecraftClient;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import pl.pvphud.Config;
import pl.pvphud.gui.Search;
import pl.pvphud.setting.Setting;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Moduł, który można włączyć w menu i który ma własne ustawienia. */
public abstract class Module {
    public final String id;
    public final Category category;
    private final Item iconItem;
    private final boolean defaultEnabled;
    private final List<Setting<?>> settings = new ArrayList<>();
    private ItemStack icon;

    protected Module(String id, Category category, Item icon, boolean defaultEnabled) {
        this.id = id;
        this.category = category;
        this.iconItem = icon;
        this.defaultEnabled = defaultEnabled;
    }

    public Config.ModuleData data() {
        return Config.get().module(id);
    }

    public boolean isEnabled() {
        Boolean e = data().enabled;
        return e != null ? e : defaultEnabled;
    }

    public void setEnabled(boolean enabled) {
        data().enabled = enabled;
    }

    public void toggle() {
        setEnabled(!isEnabled());
    }

    public Text name() {
        return Text.translatable("pvphud.module." + id);
    }

    public Text description() {
        return Text.translatable("pvphud.module." + id + ".desc");
    }

    public ItemStack icon() {
        if (icon == null) icon = new ItemStack(iconItem);
        return icon;
    }

    protected <S extends Setting<?>> S add(S setting) {
        setting.bind(this);
        settings.add(setting);
        return setting;
    }

    public List<Setting<?>> settings() {
        return Collections.unmodifiableList(settings);
    }

    /** Przywraca ustawienia domyślne (pozycja i włączenie zostają). */
    public void resetSettings() {
        data().values.clear();
    }

    /** Wysokość podglądu w ustawieniach (0 = brak). Moduły HUD mają podgląd zawsze. */
    public int previewHeight() {
        return 0;
    }

    /** Rysuje podgląd na środku (centerX, centerY). */
    public void renderPreview(pl.pvphud.compat.Gfx g, int centerX, int centerY) {
    }

    /** Wywoływane co tick gry, także gdy moduł jest wyłączony. */
    public void tick(MinecraftClient client) {
    }

    public boolean matches(String query) {
        if (query.isEmpty()) return true;
        if (Search.contains(name().getString(), query) || Search.contains(description().getString(), query)
                || Search.contains(category.title().getString(), query) || Search.contains(id, query)) {
            return true;
        }
        for (Setting<?> s : settings) {
            if (Search.contains(s.name().getString(), query)) return true;
        }
        return false;
    }

    /** Czy w wyszukiwaniu pasuje tylko po nazwie ustawienia (do podpowiedzi na karcie). */
    public Setting<?> matchingSetting(String query) {
        if (query.isEmpty() || Search.contains(name().getString(), query) || Search.contains(description().getString(), query)) {
            return null;
        }
        for (Setting<?> s : settings) {
            if (Search.contains(s.name().getString(), query)) return s;
        }
        return null;
    }
}
