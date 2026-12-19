package pl.pvphud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.class_304;
import net.minecraft.class_310;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import pl.pvphud.compat.BaseScreen;
import pl.pvphud.compat.Compat;
import pl.pvphud.compat.Gfx;
import pl.pvphud.gui.EditorScreen;
import pl.pvphud.gui.HudRenderer;
import pl.pvphud.gui.WaypointsScreen;
import pl.pvphud.module.Module;
import pl.pvphud.module.Modules;

public class PvpHudClient implements ClientModInitializer {
   public static final Logger LOGGER = LoggerFactory.getLogger("pvphud");
   private static final String CATEGORY = "category.pvphud";
   public static class_304 menuKey;
   public static class_304 zoomKey;
   public static class_304 fullbrightKey;
   public static class_304 waypointAddKey;
   public static class_304 waypointListKey;

   public void onInitializeClient() {
      Config.load();
      Gfx.smoothFont = Modules.GENERAL.smoothFont::on;
      menuKey = Compat.registerKey("key.pvphud.menu", 344, "category.pvphud");
      zoomKey = Compat.registerKey("key.pvphud.zoom", 67, "category.pvphud");
      fullbrightKey = Compat.registerKey("key.pvphud.fullbright", 71, "category.pvphud");
      waypointAddKey = Compat.registerKey("key.pvphud.waypoint_add", 66, "category.pvphud");
      waypointListKey = Compat.registerKey("key.pvphud.waypoint_list", 78, "category.pvphud");
      ClientTickEvents.END_CLIENT_TICK.register(PvpHudClient::tick);
      Compat.registerHud(HudRenderer::renderGame);
      Compat.registerWorldRender();
   }

   private static void tick(class_310 client) {
      boolean inGame = client.field_1724 != null && client.field_1755 == null;

      while (menuKey.method_1436()) {
         if (inGame) {
            BaseScreen.open(new EditorScreen(null));
         }
      }

      while (fullbrightKey.method_1436()) {
         if (inGame) {
            Modules.FULLBRIGHT.toggleWithMessage();
         }
      }

      while (waypointAddKey.method_1436()) {
         if (inGame && Modules.WAYPOINTS.isEnabled()) {
            Modules.WAYPOINTS.addHere(client);
         }
      }

      while (waypointListKey.method_1436()) {
         if (inGame) {
            BaseScreen.open(new WaypointsScreen(null));
         }
      }

      Modules.ZOOM.update(client, Compat.isHeld(zoomKey));

      for (Module m : Modules.ALL) {
         m.tick(client);
      }
   }
}
