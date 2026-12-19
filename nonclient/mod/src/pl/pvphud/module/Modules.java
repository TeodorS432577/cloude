package pl.pvphud.module;

import java.util.List;
import pl.pvphud.modules.ArmorModule;
import pl.pvphud.modules.ClockModule;
import pl.pvphud.modules.ComboModule;
import pl.pvphud.modules.CoordsModule;
import pl.pvphud.modules.CpsModule;
import pl.pvphud.modules.CrosshairModule;
import pl.pvphud.modules.FpsModule;
import pl.pvphud.modules.FullbrightModule;
import pl.pvphud.modules.GeneralModule;
import pl.pvphud.modules.ItemCounterModule;
import pl.pvphud.modules.KeystrokesModule;
import pl.pvphud.modules.LowFireModule;
import pl.pvphud.modules.MinimapModule;
import pl.pvphud.modules.NoHurtCamModule;
import pl.pvphud.modules.OptimizationModule;
import pl.pvphud.modules.PingModule;
import pl.pvphud.modules.PotionModule;
import pl.pvphud.modules.ReachModule;
import pl.pvphud.modules.ServerModule;
import pl.pvphud.modules.SpeedModule;
import pl.pvphud.modules.ToggleSprintModule;
import pl.pvphud.modules.WaypointsModule;
import pl.pvphud.modules.ZoomModule;

public final class Modules {
   public static final FpsModule FPS = new FpsModule();
   public static final CpsModule CPS = new CpsModule();
   public static final PingModule PING = new PingModule();
   public static final CoordsModule COORDS = new CoordsModule();
   public static final ArmorModule ARMOR = new ArmorModule();
   public static final PotionModule POTIONS = new PotionModule();
   public static final ClockModule CLOCK = new ClockModule();
   public static final SpeedModule SPEED = new SpeedModule();
   public static final ServerModule SERVER = new ServerModule();
   public static final KeystrokesModule KEYSTROKES = new KeystrokesModule();
   public static final ToggleSprintModule TOGGLE_SPRINT = new ToggleSprintModule();
   public static final ComboModule COMBO = new ComboModule();
   public static final ReachModule REACH = new ReachModule();
   public static final ItemCounterModule ITEM_COUNTER = new ItemCounterModule();
   public static final ZoomModule ZOOM = new ZoomModule();
   public static final CrosshairModule CROSSHAIR = new CrosshairModule();
   public static final FullbrightModule FULLBRIGHT = new FullbrightModule();
   public static final LowFireModule LOW_FIRE = new LowFireModule();
   public static final NoHurtCamModule NO_HURT_CAM = new NoHurtCamModule();
   public static final MinimapModule MINIMAP = new MinimapModule();
   public static final WaypointsModule WAYPOINTS = new WaypointsModule();
   public static final OptimizationModule OPTIMIZATION = new OptimizationModule();
   public static final GeneralModule GENERAL = new GeneralModule();
   public static final List<Module> ALL = List.of(
      FPS,
      OPTIMIZATION,
      CPS,
      PING,
      COORDS,
      MINIMAP,
      WAYPOINTS,
      ARMOR,
      POTIONS,
      CLOCK,
      SPEED,
      SERVER,
      KEYSTROKES,
      TOGGLE_SPRINT,
      COMBO,
      REACH,
      ITEM_COUNTER,
      ZOOM,
      CROSSHAIR,
      FULLBRIGHT,
      LOW_FIRE,
      NO_HURT_CAM
   );

   private Modules() {
   }
}
