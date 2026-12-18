package pl.pvphud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;

/** Ustawienia wszystkich modułów, zapisywane w config/pvphud.json. */
public class Config {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("pvphud.json");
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

    public Map<String, ModuleData> modules = new LinkedHashMap<>();

    public static Config get() {
        if (instance == null) load();
        return instance;
    }

    public ModuleData module(String id) {
        ModuleData d = modules.computeIfAbsent(id, k -> new ModuleData());
        if (d.values == null) d.values = new LinkedHashMap<>();
        return d;
    }

    public static void load() {
        Config cfg = null;
        if (Files.exists(FILE)) {
            try (Reader r = Files.newBufferedReader(FILE)) {
                cfg = GSON.fromJson(r, Config.class);
            } catch (Exception e) {
                PvpHudClient.LOGGER.warn("Nie udało się wczytać {}: {}", FILE, e.toString());
            }
        }
        if (cfg == null) cfg = new Config();
        if (cfg.modules == null) cfg.modules = new LinkedHashMap<>();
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
