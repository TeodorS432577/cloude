package pl.muzyka;

import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.List;

import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.argument;
import static net.fabricmc.fabric.api.client.command.v2.ClientCommandManager.literal;

/** Klient: komenda /spotify – dźwięk z komputera (np. Spotify) na voicechat. */
public class MuzykaClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientPlayConnectionEvents.DISCONNECT.register((h, c) -> DzwiekPC.stop());
        ClientCommandRegistrationCallback.EVENT.register((d, reg) -> d.register(literal("spotify")
                .executes(MuzykaClient::pomoc)
                .then(literal("pomoc").executes(MuzykaClient::pomoc))
                .then(literal("urzadzenia").executes(MuzykaClient::urzadzenia))
                .then(literal("urzadzenie")
                        .then(argument("numer", IntegerArgumentType.integer(1))
                                .executes(MuzykaClient::wybierz)))
                .then(literal("start").executes(MuzykaClient::start))
                .then(literal("zrodlo")
                        .then(literal("glosnik").executes(c -> zrodlo(c, DzwiekPC.Zrodlo.GLOSNIK)))
                        .then(literal("spotify").executes(c -> zrodlo(c, DzwiekPC.Zrodlo.SPOTIFY)))
                        .then(literal("urzadzenie").executes(c -> zrodlo(c, DzwiekPC.Zrodlo.URZADZENIE))))
                .then(literal("stop").executes(c -> {
                    DzwiekPC.stop();
                    ok(c, "⏹ Przestałem wysyłać dźwięk");
                    return 1;
                }))
                .then(literal("glosnosc")
                        .then(argument("procent", IntegerArgumentType.integer(0, 200)).executes(c -> {
                            DzwiekPC.glosnosc = IntegerArgumentType.getInteger(c, "procent");
                            ok(c, "🔉 Głośność dla innych: " + DzwiekPC.glosnosc + "%");
                            return 1;
                        })))
                .then(literal("odsluch").executes(c -> {
                    DzwiekPC.odsluch = !DzwiekPC.odsluch;
                    ok(c, "🎧 Odsłuch u Ciebie (tryb urządzenia): " + (DzwiekPC.odsluch ? "włączony" : "wyłączony"));
                    return 1;
                }))
                .then(literal("status").executes(MuzykaClient::status))));
    }

    private static String nazwa() {
        if (DzwiekPC.zrodlo != DzwiekPC.Zrodlo.URZADZENIE) {
            return DzwiekPC.zrodlo.opis;
        }
        return DzwiekPC.urzadzenie() == null ? "domyślne urządzenie nagrywania" : DzwiekPC.urzadzenie();
    }

    private static int start(CommandContext<FabricClientCommandSource> c) {
        DzwiekPC.start();
        String blad = DzwiekPC.sprawdzStart();
        if (blad != null) {
            c.getSource().sendError(Text.literal("Nie mogę przechwycić dźwięku: " + blad));
            return 0;
        }
        ok(c, "▶ Wysyłam na voicechat: " + nazwa());
        return 1;
    }

    private static int zrodlo(CommandContext<FabricClientCommandSource> c, DzwiekPC.Zrodlo z) {
        DzwiekPC.ustawZrodlo(z);
        ok(c, "✔ Źródło: " + nazwa());
        if (DzwiekPC.dziala()) {
            String blad = DzwiekPC.sprawdzStart();
            if (blad != null) {
                c.getSource().sendError(Text.literal("Nie mogę przechwycić dźwięku: " + blad));
            }
        }
        return 1;
    }

    private static void ok(CommandContext<FabricClientCommandSource> c, String t) {
        c.getSource().sendFeedback(Text.literal(t).formatted(Formatting.GREEN));
    }

    private static int pomoc(CommandContext<FabricClientCommandSource> c) {
        FabricClientCommandSource s = c.getSource();
        s.sendFeedback(Text.literal("🎧 Dźwięk z komputera (Spotify) na voicechat").formatted(Formatting.GOLD, Formatting.BOLD));
        String[][] l = {
                {"/spotify start", "wysyłaj to, co leci z głośników (bez dźwięku gry)"},
                {"/spotify zrodlo spotify", "wysyłaj tylko Spotify"},
                {"/spotify zrodlo glosnik", "wysyłaj cały dźwięk komputera oprócz Minecrafta"},
                {"/spotify urzadzenia", "lista urządzeń nagrywania (mikrofon, kabel)"},
                {"/spotify urzadzenie <nr>", "wysyłaj z urządzenia nagrywania"},
                {"/spotify stop", "przestań"},
                {"/spotify glosnosc <0-200>", "głośność dla innych"},
                {"/spotify odsluch", "odsłuch (tylko przy urządzeniu nagrywania)"},
                {"/spotify status", "co jest ustawione"},
        };
        for (String[] x : l) {
            s.sendFeedback(Text.literal(x[0]).formatted(Formatting.YELLOW)
                    .append(Text.literal(" – " + x[1]).formatted(Formatting.GRAY)));
        }
        return 1;
    }

    private static int urzadzenia(CommandContext<FabricClientCommandSource> c) {
        List<String> u = DzwiekPC.urzadzenia();
        if (u.isEmpty()) {
            c.getSource().sendError(Text.literal("Nie znalazłem żadnych urządzeń nagrywania."));
            return 0;
        }
        for (int i = 0; i < u.size(); i++) {
            boolean wybrane = u.get(i).equals(DzwiekPC.urzadzenie());
            c.getSource().sendFeedback(Text.literal((i + 1) + ". " + u.get(i) + (wybrane ? "  ✔" : ""))
                    .formatted(wybrane ? Formatting.GREEN : Formatting.AQUA));
        }
        return u.size();
    }

    private static int wybierz(CommandContext<FabricClientCommandSource> c) {
        List<String> u = DzwiekPC.urzadzenia();
        int nr = IntegerArgumentType.getInteger(c, "numer");
        if (nr > u.size()) {
            c.getSource().sendError(Text.literal("Nie ma urządzenia nr " + nr + ". Zobacz /spotify urzadzenia"));
            return 0;
        }
        DzwiekPC.ustawUrzadzenie(u.get(nr - 1));
        ok(c, "✔ Urządzenie: " + u.get(nr - 1));
        return 1;
    }

    private static int status(CommandContext<FabricClientCommandSource> c) {
        FabricClientCommandSource s = c.getSource();
        s.sendFeedback(Text.literal("Źródło: " + nazwa()).formatted(Formatting.AQUA));
        s.sendFeedback(Text.literal("Wysyłanie: " + (DzwiekPC.dziala() ? "TAK" : "nie")
                + ", głośność " + DzwiekPC.glosnosc + "%, odsłuch " + (DzwiekPC.odsluch ? "wł." : "wył."))
                .formatted(Formatting.AQUA));
        if (DzwiekPC.blad != null) {
            s.sendError(Text.literal("Błąd: " + DzwiekPC.blad));
        }
        return 1;
    }
}
