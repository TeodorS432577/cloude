package pl.pvphud.module;

import pl.pvphud.modules.*;

import java.util.List;

/** Wszystkie moduły w kolejności wyświetlania w menu. */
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
    /** Ustawienia ogólne – bez karty w menu. */
    public static final GeneralModule GENERAL = new GeneralModule();

    public static final List<Module> ALL = List.of(
            FPS, CPS, PING, COORDS, MINIMAP, WAYPOINTS, ARMOR, POTIONS, CLOCK, SPEED, SERVER,
            KEYSTROKES, TOGGLE_SPRINT, COMBO, REACH, ITEM_COUNTER,
            ZOOM, CROSSHAIR, FULLBRIGHT, LOW_FIRE, NO_HURT_CAM);

    private Modules() {
    }
}
