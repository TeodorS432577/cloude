package pl.pvphud;

import net.minecraft.util.Util;

import java.util.ArrayDeque;
import java.util.Deque;

/** Liczy kliknięcia myszą z ostatniej sekundy. */
public final class Cps {
    private static final Deque<Long> LEFT = new ArrayDeque<>();
    private static final Deque<Long> RIGHT = new ArrayDeque<>();

    private Cps() {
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
}
