package pl.pvphud.waypoint;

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
import net.minecraft.class_310;
import net.minecraft.class_642;
import pl.pvphud.PvpHudClient;
import pl.pvphud.compat.Compat;

public final class Waypoints {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("pvphud-waypoints.json");
   private static final Type TYPE = (new TypeToken<LinkedHashMap<String, List<Waypoint>>>() {}).getType();
   public static final int[] COLORS = new int[]{16733525, 16755200, 16777045, 5635925, 5636095, 5609983, 11167487, 16742348};
   private static Map<String, List<Waypoint>> data;

   private Waypoints() {
   }

   public static String worldKey() {
      class_310 c = class_310.method_1551();
      String sp = Compat.singleplayerWorld();
      if (sp != null) {
         return "sp:" + sp;
      } else {
         class_642 info = c.method_1558();
         return info != null ? "mp:" + info.field_3761 : "other";
      }
   }

   public static String dimension() {
      class_310 c = class_310.method_1551();
      return c.field_1687 == null ? "" : c.field_1687.method_27983().method_29177().toString();
   }

   public static List<Waypoint> current() {
      load();
      return data.computeIfAbsent(worldKey(), k -> new ArrayList<>());
   }

   public static Waypoint add(String name, int x, int y, int z, int color, boolean death) {
      Waypoint w = new Waypoint();
      w.name = name;
      w.x = x;
      w.y = y;
      w.z = z;
      w.color = color;
      w.dimension = dimension();
      w.death = death;
      current().add(w);
      save();
      return w;
   }

   public static void remove(Waypoint w) {
      current().remove(w);
      save();
   }

   public static int nextColor() {
      return COLORS[current().size() % COLORS.length];
   }

   public static void load() {
      if (data == null) {
         Map<String, List<Waypoint>> loaded = null;
         if (Files.exists(FILE)) {
            try (Reader r = Files.newBufferedReader(FILE)) {
               loaded = (Map<String, List<Waypoint>>)GSON.fromJson(r, TYPE);
            } catch (Exception var6) {
               PvpHudClient.LOGGER.warn("Nie udało się wczytać {}: {}", FILE, var6.toString());
            }
         }

         data = (Map<String, List<Waypoint>>)(loaded != null ? loaded : new LinkedHashMap<>());
      }
   }

   public static void save() {
      if (data != null) {
         try {
            Files.createDirectories(FILE.getParent());

            try (Writer w = Files.newBufferedWriter(FILE)) {
               GSON.toJson(data, TYPE, w);
            }
         } catch (Exception var5) {
            PvpHudClient.LOGGER.warn("Nie udało się zapisać {}: {}", FILE, var5.toString());
         }
      }
   }
}
