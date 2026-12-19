package pl.pvphud;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.loader.api.FabricLoader;

public class Config {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("pvphud.json");
   private static final Type PROFILE = (new TypeToken<LinkedHashMap<String, Config.ModuleData>>() {}).getType();
   public static final String DEFAULT = "Domyślny";
   private static Config instance;
   public String active = "Domyślny";
   public Map<String, Map<String, Config.ModuleData>> profiles = new LinkedHashMap<>();
   public Map<String, Config.ModuleData> modules;

   public static Config get() {
      if (instance == null) {
         load();
      }

      return instance;
   }

   private Map<String, Config.ModuleData> current() {
      Map<String, Config.ModuleData> p = this.profiles.get(this.active);
      if (p == null) {
         this.active = this.profiles.isEmpty() ? "Domyślny" : this.profiles.keySet().iterator().next();
         p = this.profiles.computeIfAbsent(this.active, k -> new LinkedHashMap<>());
      }

      return p;
   }

   public Config.ModuleData module(String id) {
      Config.ModuleData d = this.current().computeIfAbsent(id, k -> new Config.ModuleData());
      if (d.values == null) {
         d.values = new LinkedHashMap<>();
      }

      return d;
   }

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

   public static String createProfile(String baseName) {
      Config c = get();
      String name = baseName;

      for (int i = 2; c.profiles.containsKey(name); i++) {
         name = baseName + " " + i;
      }

      Map<String, Config.ModuleData> copy = (Map<String, Config.ModuleData>)GSON.fromJson(GSON.toJsonTree(c.current(), PROFILE), PROFILE);
      c.profiles.put(name, copy);
      c.active = name;
      save();
      return name;
   }

   public static boolean rename(String oldName, String requested) {
      Config c = get();
      String newName = requested.trim();
      if (!newName.isEmpty() && !newName.equals(oldName) && !c.profiles.containsKey(newName)) {
         Map<String, Map<String, Config.ModuleData>> renamed = new LinkedHashMap<>();
         c.profiles.forEach((k, v) -> renamed.put(k.equals(oldName) ? newName : k, (Map<String, Config.ModuleData>)v));
         c.profiles = renamed;
         if (c.active.equals(oldName)) {
            c.active = newName;
         }

         save();
         return true;
      } else {
         return false;
      }
   }

   public static void delete(String name) {
      Config c = get();
      if (c.profiles.size() > 1) {
         c.profiles.remove(name);
         if (c.active.equals(name)) {
            c.active = c.profiles.keySet().iterator().next();
         }

         save();
      }
   }

   private void addPresets() {
      this.profiles.computeIfAbsent("Domyślny", k -> new LinkedHashMap<>());
      this.preset(
         "PvP", Map.of("keystrokes", true, "cps", true, "combo", true, "reach", true, "item_counter", true, "coords", false, "minimap", false, "clock", false)
      );
      this.preset(
         "Survival",
         Map.of(
            "minimap",
            true,
            "waypoints",
            true,
            "coords",
            true,
            "clock",
            true,
            "keystrokes",
            false,
            "cps",
            false,
            "combo",
            false,
            "reach",
            false,
            "toggle_sprint",
            false
         )
      );
      this.preset("Minimalny", Map.of("coords", false, "keystrokes", false, "cps", false, "toggle_sprint", false, "potions", false, "crosshair", false));
   }

   private void preset(String name, Map<String, Boolean> enabled) {
      Map<String, Config.ModuleData> p = new LinkedHashMap<>();
      enabled.forEach((id, on) -> {
         Config.ModuleData d = new Config.ModuleData();
         d.enabled = on;
         p.put(id, d);
      });
      this.profiles.putIfAbsent(name, p);
   }

   public static void load() {
      Config cfg = null;
      if (Files.exists(FILE)) {
         try (Reader r = Files.newBufferedReader(FILE)) {
            cfg = (Config)GSON.fromJson(r, Config.class);
         } catch (Exception var6) {
            PvpHudClient.LOGGER.warn("Nie udało się wczytać {}: {}", FILE, var6.toString());
         }
      }

      if (cfg == null) {
         cfg = new Config();
      }

      if (cfg.profiles == null) {
         cfg.profiles = new LinkedHashMap<>();
      }

      if (cfg.profiles.isEmpty()) {
         if (cfg.modules != null) {
            cfg.profiles.put("Domyślny", cfg.modules);
         }

         cfg.addPresets();
      }

      cfg.modules = null;
      if (cfg.active == null || !cfg.profiles.containsKey(cfg.active)) {
         cfg.active = cfg.profiles.keySet().iterator().next();
      }

      instance = cfg;
   }

   public static void save() {
      try {
         Files.createDirectories(FILE.getParent());

         try (Writer w = Files.newBufferedWriter(FILE)) {
            GSON.toJson(get(), w);
         }
      } catch (Exception var5) {
         PvpHudClient.LOGGER.warn("Nie udało się zapisać {}: {}", FILE, var5.toString());
      }
   }

   public static class ModuleData {
      public Boolean enabled;
      public Integer anchorX;
      public Integer offsetX;
      public Integer anchorY;
      public Integer offsetY;
      public Map<String, Object> values = new LinkedHashMap<>();
   }
}
