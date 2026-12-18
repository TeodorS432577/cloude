package pl.pvphud.setting;

import net.minecraft.text.Text;
import pl.pvphud.module.Module;

/** Jedna opcja modułu. Wartość trzymana jest w Config (mapa values modułu). */
public abstract class Setting<T> {
    public enum Section { GENERAL, STYLE }

    public final String id;
    public final Section section;
    protected Module owner;

    protected Setting(String id, Section section) {
        this.id = id;
        this.section = section;
    }

    public void bind(Module module) {
        this.owner = module;
    }

    public Text name() {
        return Text.translatable("pvphud.setting." + id);
    }

    protected Object raw() {
        return owner.data().values.get(id);
    }

    protected void store(Object value) {
        owner.data().values.put(id, value);
    }

    public void reset() {
        owner.data().values.remove(id);
    }

    public abstract T get();
}
