package pl.pvphud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Ustawienia modułów w profilach (np. Domyślny, PvP, Survival), zapisywane w config/nonclient.json.
 * Każdy profil to osobny zestaw włączonych modułów, ich opcji i pozycji.
 */
public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("nonclient.json");
    private static final Path OLD_FILE = FabricLoader.getInstance().getConfigDir().resolve("pvphud.json");
    private static final Type PROFILE = new TypeToken<LinkedHashMap<String, ModuleData>>() {
    }.getType();
    public static final String DEFAULT = "Domyślny";
    private static Config instance;

    public static class ModuleData {
        public Boolean enabled;
        /** Pozycja: kotwica (0 = lewo/góra, 1 = środek, 2 = prawo/dół) i odległość od niej w pikselach GUI. */
        public Integer anchorX;
        public Integer offsetX;
        public Integer anchorY;
        public Integer offsetY;
        public Map<String, Object> values = new LinkedHashMap<>();
    }

    public String active = DEFAULT;
    public Map<String, Map<String, ModuleData>> profiles = new LinkedHashMap<>();
    /** Stary format (jeden zestaw ustawień) – przenoszony do profilu „Domyślny”. */
    public Map<String, ModuleData> modules;

    public static Config get() {
        if (instance == null) load();
        return instance;
    }

    private Map<String, ModuleData> current() {
        Map<String, ModuleData> p = profiles.get(active);
        if (p == null) {
            active = profiles.isEmpty() ? DEFAULT : profiles.keySet().iterator().next();
            p = profiles.computeIfAbsent(active, k -> new LinkedHashMap<>());
        }
        return p;
    }

    public ModuleData module(String id) {
        ModuleData d = current().computeIfAbsent(id, k -> new ModuleData());
        if (d.values == null) d.values = new LinkedHashMap<>();
        return d;
    }

    // ---------- profile ----------

    public static List<String> profileNames() {
        return new ArrayList<>(get().profiles.keySet());
    }

    public static String activeProfile() {
        return get().active;
    }

    public static void switchTo(String name) {
        if (get().profiles.containsKey(name)) {
            get().active = name;
            save();
        }
    }

    /** Kopia obecnego profilu pod nową nazwą; staje się aktywna. */
    public static String createProfile(String baseName) {
        Config c = get();
        String name = baseName;
        for (int i = 2; c.profiles.containsKey(name); i++) name = baseName + " " + i;
        Map<String, ModuleData> copy = GSON.fromJson(GSON.toJsonTree(c.current(), PROFILE), PROFILE);
        c.profiles.put(name, copy);
        c.active = name;
        save();
        return name;
    }

    public static boolean rename(String oldName, String requested) {
        Config c = get();
        String newName = requested.trim();
        if (newName.isEmpty() || newName.equals(oldName) || c.profiles.containsKey(newName)) return false;
        Map<String, Map<String, ModuleData>> renamed = new LinkedHashMap<>();
        c.profiles.forEach((k, v) -> renamed.put(k.equals(oldName) ? newName : k, v));
        c.profiles = renamed;
        if (c.active.equals(oldName)) c.active = newName;
        save();
        return true;
    }

    public static void delete(String name) {
        Config c = get();
        if (c.profiles.size() <= 1) return;
        c.profiles.remove(name);
        if (c.active.equals(name)) c.active = c.profiles.keySet().iterator().next();
        save();
    }

    /** Gotowe profile przy pierwszym uruchomieniu. */
    private void addPresets() {
        profiles.computeIfAbsent(DEFAULT, k -> new LinkedHashMap<>());
        preset("PvP", Map.of("keystrokes", true, "cps", true, "combo", true, "reach", true, "item_counter", true,
                "coords", false, "minimap", false, "clock", false));
        preset("Survival", Map.of("minimap", true, "waypoints", true, "coords", true, "clock", true,
                "keystrokes", false, "cps", false, "combo", false, "reach", false, "toggle_sprint", false));
        preset("Minimalny", Map.of("coords", false, "keystrokes", false, "cps", false, "toggle_sprint", false,
                "potions", false, "crosshair", false));
    }

    private void preset(String name, Map<String, Boolean> enabled) {
        Map<String, ModuleData> p = new LinkedHashMap<>();
        enabled.forEach((id, on) -> {
            ModuleData d = new ModuleData();
            d.enabled = on;
            p.put(id, d);
        });
        profiles.putIfAbsent(name, p);
    }

    // ---------- plik ----------

    public static void load() {
        Config cfg = null;
        Path source = Files.exists(FILE) ? FILE : OLD_FILE; // ustawienia ze starej nazwy (PvP HUD)
        if (Files.exists(source)) {
            try (Reader r = Files.newBufferedReader(source)) {
                cfg = GSON.fromJson(r, Config.class);
            } catch (Exception e) {
                PvpHudClient.LOGGER.warn("Nie udało się wczytać {}: {}", FILE, e.toString());
            }
        }
        if (cfg == null) cfg = new Config();
        if (cfg.profiles == null) cfg.profiles = new LinkedHashMap<>();
        if (cfg.profiles.isEmpty()) {
            if (cfg.modules != null) cfg.profiles.put(DEFAULT, cfg.modules);
            cfg.addPresets();
        }
        cfg.modules = null;
        if (cfg.active == null || !cfg.profiles.containsKey(cfg.active)) cfg.active = cfg.profiles.keySet().iterator().next();
        instance = cfg;
    }

    public static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer w = Files.newBufferedWriter(FILE)) {
                GSON.toJson(get(), w);
            }
        } catch (Exception e) {
            PvpHudClient.LOGGER.warn("Nie udało się zapisać {}: {}", FILE, e.toString());
        }
    }
}
