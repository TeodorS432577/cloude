package pl.pvphud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.text.Text;

import java.util.List;

/** Lista wszystkich elementów HUD-a i domyślne pozycje (ułamek szerokości/wysokości ekranu). */
public final class HudElements {
    public static final HudElement FPS = new TextElement("fps", 0, 0, true,
            (c, preview) -> List.of(Text.literal(c.getCurrentFps() + " FPS")));

    public static final HudElement CPS = new TextElement("cps", 0, 0.08, true,
            (c, preview) -> List.of(Text.literal(Cps.left() + " | " + Cps.right() + " CPS")));

    public static final HudElement PING = new TextElement("ping", 0, 0.16, true,
            (c, preview) -> List.of(Text.literal(ping(c) + " ms")));

    public static final HudElement SPRINT = new TextElement("sprint", 0, 0.24, true, HudElements::sprintLines);

    public static final HudElement COORDS = new TextElement("coords", 0, 0.34, false, HudElements::coordLines);

    public static final HudElement KEYSTROKES = new KeystrokesElement(1, 0.3);

    public static final HudElement ARMOR = new ArmorElement(1, 1);

    public static final List<HudElement> ALL = List.of(FPS, CPS, PING, SPRINT, COORDS, KEYSTROKES, ARMOR);

    private HudElements() {
    }

    private static int ping(MinecraftClient c) {
        if (c.player == null || c.getNetworkHandler() == null) return 0;
        PlayerListEntry entry = c.getNetworkHandler().getPlayerListEntry(c.player.getUuid());
        return entry == null ? 0 : entry.getLatency();
    }

    private static List<Text> sprintLines(MinecraftClient c, boolean preview) {
        if (HudConfig.get().toggleSprint) return List.of(Text.translatable("pvphud.sprint.toggled"));
        if (preview || (c.player != null && c.player.isSprinting())) return List.of(Text.translatable("pvphud.sprint.vanilla"));
        return List.of();
    }

    private static List<Text> coordLines(MinecraftClient c, boolean preview) {
        ClientPlayerEntity p = c.player;
        if (p == null) return List.of(Text.literal("X: 0"), Text.literal("Y: 0"), Text.literal("Z: 0"));
        return List.of(
                Text.literal(String.format("X: %.1f", p.getX())),
                Text.literal(String.format("Y: %.1f", p.getY())),
                Text.literal(String.format("Z: %.1f", p.getZ())),
                Text.translatable("pvphud.facing",
                        Text.translatable("pvphud.dir." + p.getHorizontalFacing().asString())));
    }
}
