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

/** Ustawienia zapisywane w config/pvphud.json. */
public class HudConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("pvphud.json");

    /** Dostępne kolory tekstu (ARGB). */
    public static final int[] COLORS = {0xFFFFFFFF, 0xFF55FFFF, 0xFFFFAA00, 0xFF55FF55, 0xFFFF55FF, 0xFFFF5555};

    public static class Element {
        public boolean enabled = true;
        /** Pozycja jako ułamek wolnego miejsca: 0 = lewa/górna krawędź, 1 = prawa/dolna. */
        public double x;
        public double y;

        public Element() {
        }

        public Element(double x, double y) {
            this.x = x;
            this.y = y;
        }
    }

    public Map<String, Element> elements = new LinkedHashMap<>();
    public boolean toggleSprint = true;
    public boolean background = true;
    public int colorIndex = 0;

    private static HudConfig instance;

    public static HudConfig get() {
        if (instance == null) load();
        return instance;
    }

    public int textColor() {
        return COLORS[Math.floorMod(colorIndex, COLORS.length)];
    }

    /** Ustawienia elementu; jeśli go nie ma w pliku, bierze domyślne. */
    public Element element(HudElement e) {
        return elements.computeIfAbsent(e.id(), k -> new Element(e.defaultX(), e.defaultY()));
    }

    public void resetPositions() {
        for (HudElement e : HudElements.ALL) {
            Element c = element(e);
            c.x = e.defaultX();
            c.y = e.defaultY();
        }
    }

    public static void load() {
        HudConfig cfg = null;
        if (Files.exists(FILE)) {
            try (Reader r = Files.newBufferedReader(FILE)) {
                cfg = GSON.fromJson(r, HudConfig.class);
            } catch (Exception ex) {
                PvpHudClient.LOGGER.warn("Nie udało się wczytać {}: {}", FILE, ex.toString());
            }
        }
        if (cfg == null) cfg = new HudConfig();
        if (cfg.elements == null) cfg.elements = new LinkedHashMap<>();
        instance = cfg;
    }

    public void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (Writer w = Files.newBufferedWriter(FILE)) {
                GSON.toJson(this, w);
            }
        } catch (Exception ex) {
            PvpHudClient.LOGGER.warn("Nie udało się zapisać {}: {}", FILE, ex.toString());
        }
    }
}
