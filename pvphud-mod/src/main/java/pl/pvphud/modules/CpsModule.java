package pl.pvphud.modules;

import net.minecraft.item.Items;
import net.minecraft.util.Util;
import pl.pvphud.module.Category;
import pl.pvphud.module.Pos;
import pl.pvphud.module.TextModule;
import pl.pvphud.setting.BoolSetting;
import pl.pvphud.setting.Setting.Section;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

public class CpsModule extends TextModule {
    private static final Deque<Long> LEFT = new ArrayDeque<>();
    private static final Deque<Long> RIGHT = new ArrayDeque<>();

    private final BoolSetting showRight = add(new BoolSetting("cps_right", Section.GENERAL, true));

    public CpsModule() {
        super("cps", Category.PVP, Items.TRIPWIRE_HOOK, true, Pos.topRight(2, 38), false);
    }

    public static void click(int button) {
        if (button == 0) LEFT.addLast(Util.getMeasuringTimeMs());
        else if (button == 1) RIGHT.addLast(Util.getMeasuringTimeMs());
    }

    public static int left() {
        return count(LEFT);
    }

    public static int right() {
        return count(RIGHT);
    }

    private static int count(Deque<Long> clicks) {
        long limit = Util.getMeasuringTimeMs() - 1000;
        while (!clicks.isEmpty() && clicks.peekFirst() < limit) clicks.pollFirst();
        return clicks.size();
    }

    @Override
    protected List<String> lines(boolean preview) {
        return List.of(showRight.on() ? left() + " | " + right() + " CPS" : left() + " CPS");
    }
}
