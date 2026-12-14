package pl.muzyka;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import de.maxhenkel.voicechat.api.VoicechatServerApi;
import net.minecraft.server.MinecraftServer;
import net.minecraft.command.CommandSource;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.URI;
import java.net.URLDecoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

import static net.minecraft.server.command.CommandManager.argument;
import static net.minecraft.server.command.CommandManager.literal;

/** Komenda /muzyka. */
public final class Komendy {
    private static final long MAX_POBIERANIE = 100L * 1024 * 1024;

    private Komendy() {}

    private enum Tryb { Z_GRACZA, GLOSNIK, WSZYSCY }

    private static final SuggestionProvider<ServerCommandSource> PLIKI =
            (c, b) -> CommandSource.suggestMatching(pliki(), b);

    public static void zarejestruj(CommandDispatcher<ServerCommandSource> d) {
        d.register(literal("muzyka")
                .executes(Komendy::pomoc)
                .then(literal("pomoc").executes(Komendy::pomoc))
                .then(literal("lista").executes(Komendy::lista))
                .then(literal("graj")
                        .then(argument("plik", StringArgumentType.greedyString()).suggests(PLIKI)
                                .executes(c -> graj(c, Tryb.Z_GRACZA))))
                .then(literal("glosnik")
                        .then(argument("plik", StringArgumentType.greedyString()).suggests(PLIKI)
                                .executes(c -> graj(c, Tryb.GLOSNIK))))
                .then(literal("wszyscy")
                        .requires(s -> CommandManager.GAMEMASTERS_CHECK.allows(s.getPermissions()))
                        .then(argument("plik", StringArgumentType.greedyString()).suggests(PLIKI)
                                .executes(c -> graj(c, Tryb.WSZYSCY))))
                .then(literal("stop")
                        .executes(Komendy::stop)
                        .then(literal("wszystko")
                                .requires(s -> CommandManager.GAMEMASTERS_CHECK.allows(s.getPermissions()))
                                .executes(Komendy::stopWszystko)))
                .then(literal("glosnosc")
                        .then(argument("procent", IntegerArgumentType.integer(0, 200))
                                .executes(Komendy::glosnosc)))
                .then(literal("zasieg")
                        .then(argument("bloki", IntegerArgumentType.integer(1, 256))
                                .executes(Komendy::zasieg)))
                .then(literal("petla").executes(Komendy::petla))
                .then(literal("teraz").executes(Komendy::teraz))
                .then(literal("pobierz")
                        .requires(s -> CommandManager.GAMEMASTERS_CHECK.allows(s.getPermissions()))
                        .then(argument("link", StringArgumentType.greedyString())
                                .executes(Komendy::pobierz))));
    }

    private static int pomoc(CommandContext<ServerCommandSource> c) {
        ServerCommandSource s = c.getSource();
        s.sendFeedback(() -> Text.literal("🎵 Muzyka na voicechacie").formatted(Formatting.GOLD, Formatting.BOLD), false);
        linia(s, "/muzyka lista", "pliki w folderze config/muzyka");
        linia(s, "/muzyka graj <plik>", "muzyka leci od Ciebie (słyszą gracze obok)");
        linia(s, "/muzyka glosnik <plik>", "głośnik w miejscu, gdzie stoisz");
        linia(s, "/muzyka wszyscy <plik>", "radio – słyszą wszyscy (OP)");
        linia(s, "/muzyka stop", "zatrzymaj swoją muzykę");
        linia(s, "/muzyka glosnosc <0-200>", "głośność w %");
        linia(s, "/muzyka zasieg <bloki>", "z jak daleka słychać");
        linia(s, "/muzyka petla", "powtarzanie utworu wł./wył.");
        linia(s, "/muzyka teraz", "co teraz gra");
        linia(s, "/muzyka pobierz <link>", "pobierz MP3/WAV z internetu (OP)");
        return 1;
    }

    private static void linia(ServerCommandSource s, String komenda, String opis) {
        s.sendFeedback(() -> Text.literal(komenda).formatted(Formatting.YELLOW)
                .append(Text.literal(" – " + opis).formatted(Formatting.GRAY)), false);
    }

    private static List<String> pliki() {
        try (Stream<Path> s = Files.list(MuzykaMod.folder())) {
            return s.filter(Files::isRegularFile)
                    .map(p -> p.getFileName().toString())
                    .filter(Dekoder::obslugiwany)
                    .sorted(String.CASE_INSENSITIVE_ORDER)
                    .toList();
        } catch (IOException e) {
            return List.of();
        }
    }

    private static int lista(CommandContext<ServerCommandSource> c) {
        List<String> p = pliki();
        ServerCommandSource s = c.getSource();
        if (p.isEmpty()) {
            s.sendFeedback(() -> Text.literal("Brak muzyki. Wrzuć pliki .mp3 lub .wav do: "
                    + MuzykaMod.folder().toAbsolutePath()).formatted(Formatting.YELLOW), false);
            return 0;
        }
        s.sendFeedback(() -> Text.literal("Utwory (" + p.size() + "):").formatted(Formatting.GOLD), false);
        for (String n : p) {
            s.sendFeedback(() -> Text.literal(" ♪ " + n).formatted(Formatting.AQUA), false);
        }
        return p.size();
    }

    private static VoicechatServerApi api(ServerCommandSource s) {
        VoicechatServerApi api = MuzykaPlugin.api();
        if (api == null) {
            s.sendError(Text.literal("Simple Voice Chat nie działa na tym serwerze."));
        }
        return api;
    }

    /** Znajduje plik w folderze muzyki (dokładna nazwa, bez rozszerzenia albo początek nazwy). */
    private static Path znajdz(String nazwa) {
        Path folder = MuzykaMod.folder().toAbsolutePath().normalize();
        Path p = folder.resolve(nazwa).normalize();
        if (p.startsWith(folder) && Files.isRegularFile(p)) {
            return p;
        }
        String n = nazwa.toLowerCase();
        List<String> wszystkie = pliki();
        for (String plik : wszystkie) {
            String bez = plik.substring(0, plik.lastIndexOf('.')).toLowerCase();
            if (bez.equals(n)) {
                return folder.resolve(plik);
            }
        }
        for (String plik : wszystkie) {
            if (plik.toLowerCase().startsWith(n)) {
                return folder.resolve(plik);
            }
        }
        return null;
    }

    private static int graj(CommandContext<ServerCommandSource> c, Tryb tryb) throws CommandSyntaxException {
        ServerCommandSource s = c.getSource();
        VoicechatServerApi api = api(s);
        if (api == null) {
            return 0;
        }
        String nazwa = StringArgumentType.getString(c, "plik");
        Path plik = znajdz(nazwa);
        if (plik == null) {
            s.sendError(Text.literal("Nie ma utworu „" + nazwa + "”. Sprawdź /muzyka lista"));
            return 0;
        }
        ServerPlayerEntity gracz = tryb == Tryb.WSZYSCY ? s.getPlayer() : s.getPlayerOrThrow();
        UUID kto = gracz != null ? gracz.getUuid() : Odtwarzacz.WSZYSCY;
        String utwor = plik.getFileName().toString();
        MinecraftServer server = s.getServer();
        s.sendFeedback(() -> Text.literal("⏳ Wczytuję " + utwor + "…").formatted(Formatting.GRAY), false);

        CompletableFuture.supplyAsync(() -> {
            try {
                return Dekoder.wczytaj(plik, api);
            } catch (Exception e) {
                throw new RuntimeException(e.getMessage() != null ? e.getMessage() : e.toString(), e);
            }
        }).whenComplete((dane, blad) -> server.execute(() -> {
            if (blad != null) {
                Throwable przyczyna = blad.getCause() != null ? blad.getCause() : blad;
                MuzykaMod.LOG.warn("Nie udało się wczytać {}", plik, przyczyna);
                s.sendError(Text.literal("Nie mogę odtworzyć " + utwor + ": " + przyczyna.getMessage()));
                return;
            }
            try {
                String czas = czas(dane.length / Dekoder.CZESTOTLIWOSC);
                switch (tryb) {
                    case Z_GRACZA -> {
                        if (gracz.isRemoved()) return;
                        Odtwarzacz.zGracza(api, gracz, utwor, dane);
                        ok(s, "▶ Grasz: " + utwor + " (" + czas + ") – słychać w promieniu "
                                + Odtwarzacz.ustawienia(kto).zasieg + " bloków");
                    }
                    case GLOSNIK -> {
                        if (gracz.isRemoved()) return;
                        Odtwarzacz.glosnik(api, gracz, utwor, dane);
                        ok(s, "🔊 Głośnik gra: " + utwor + " (" + czas + ")");
                    }
                    case WSZYSCY -> {
                        int ilu = Odtwarzacz.wszyscy(api, server, kto, utwor, dane);
                        if (ilu == 0) {
                            s.sendError(Text.literal("Nikt nie ma połączonego voicechatu."));
                        } else {
                            ok(s, "📻 Radio gra: " + utwor + " (" + czas + ") – słucha " + ilu + " graczy");
                        }
                    }
                }
            } catch (Exception e) {
                MuzykaMod.LOG.warn("Błąd odtwarzania {}", plik, e);
                s.sendError(Text.literal("Błąd odtwarzania: " + e.getMessage()));
            }
        }));
        return 1;
    }

    private static void ok(ServerCommandSource s, String tekst) {
        s.sendFeedback(() -> Text.literal(tekst).formatted(Formatting.GREEN), false);
    }

    private static String czas(int sekundy) {
        return String.format("%d:%02d", sekundy / 60, sekundy % 60);
    }

    private static int stop(CommandContext<ServerCommandSource> c) throws CommandSyntaxException {
        ServerPlayerEntity p = c.getSource().getPlayerOrThrow();
        boolean byl = Odtwarzacz.zatrzymaj(p.getUuid());
        // OP zatrzymuje też radio
        if (CommandManager.GAMEMASTERS_CHECK.allows(c.getSource().getPermissions())) {
            byl |= Odtwarzacz.zatrzymaj(Odtwarzacz.WSZYSCY);
        }
        if (byl) {
            ok(c.getSource(), "⏹ Zatrzymano muzykę");
        } else {
            c.getSource().sendError(Text.literal("Nic nie gra."));
        }
        return byl ? 1 : 0;
    }

    private static int stopWszystko(CommandContext<ServerCommandSource> c) {
        int ile = Odtwarzacz.aktywne().size();
        Odtwarzacz.zatrzymajWszystko();
        ok(c.getSource(), "⏹ Zatrzymano całą muzykę (" + ile + ")");
        return ile;
    }

    private static int glosnosc(CommandContext<ServerCommandSource> c) throws CommandSyntaxException {
        ServerPlayerEntity p = c.getSource().getPlayerOrThrow();
        int v = IntegerArgumentType.getInteger(c, "procent");
        Odtwarzacz.ustawienia(p.getUuid()).glosnosc = v;
        ok(c.getSource(), "🔉 Głośność Twojej muzyki: " + v + "%");
        return v;
    }

    private static int zasieg(CommandContext<ServerCommandSource> c) throws CommandSyntaxException {
        ServerPlayerEntity p = c.getSource().getPlayerOrThrow();
        int v = IntegerArgumentType.getInteger(c, "bloki");
        Odtwarzacz.ustawienia(p.getUuid()).zasieg = v;
        Odtwarzacz.odswiezZasieg(p.getUuid());
        ok(c.getSource(), "📏 Zasięg muzyki: " + v + " bloków");
        return v;
    }

    private static int petla(CommandContext<ServerCommandSource> c) throws CommandSyntaxException {
        ServerPlayerEntity p = c.getSource().getPlayerOrThrow();
        Odtwarzacz.Ustawienia u = Odtwarzacz.ustawienia(p.getUuid());
        u.petla = !u.petla;
        ok(c.getSource(), "🔁 Powtarzanie: " + (u.petla ? "włączone" : "wyłączone"));
        return 1;
    }

    private static int teraz(CommandContext<ServerCommandSource> c) {
        ServerCommandSource s = c.getSource();
        Map<UUID, Odtwarzacz.Zrodlo> a = Odtwarzacz.aktywne();
        if (a.isEmpty()) {
            s.sendFeedback(() -> Text.literal("Nic teraz nie gra.").formatted(Formatting.GRAY), false);
            return 0;
        }
        MinecraftServer server = s.getServer();
        a.forEach((kto, z) -> {
            String nazwa;
            if (kto.equals(Odtwarzacz.WSZYSCY)) {
                nazwa = "Radio";
            } else {
                ServerPlayerEntity p = server.getPlayerManager().getPlayer(kto);
                nazwa = p != null ? p.getName().getString() : "?";
            }
            s.sendFeedback(() -> Text.literal(" ♪ " + nazwa + " (" + z.tryb + "): ").formatted(Formatting.GOLD)
                    .append(Text.literal(z.utwor).formatted(Formatting.AQUA)), false);
        });
        return a.size();
    }

    private static int pobierz(CommandContext<ServerCommandSource> c) {
        ServerCommandSource s = c.getSource();
        String link = StringArgumentType.getString(c, "link").trim();
        URI uri;
        try {
            uri = URI.create(link);
            if (!"http".equals(uri.getScheme()) && !"https".equals(uri.getScheme())) {
                throw new IllegalArgumentException();
            }
        } catch (Exception e) {
            s.sendError(Text.literal("To nie jest poprawny link http(s)."));
            return 0;
        }
        MinecraftServer server = s.getServer();
        s.sendFeedback(() -> Text.literal("⏳ Pobieram…").formatted(Formatting.GRAY), false);
        CompletableFuture.supplyAsync(() -> {
            try {
                return pobierzPlik(uri);
            } catch (Exception e) {
                throw new RuntimeException(e.getMessage() != null ? e.getMessage() : e.toString(), e);
            }
        }).whenComplete((nazwa, blad) -> server.execute(() -> {
            if (blad != null) {
                Throwable p = blad.getCause() != null ? blad.getCause() : blad;
                s.sendError(Text.literal("Nie udało się pobrać: " + p.getMessage()));
            } else {
                ok(s, "✔ Zapisano „" + nazwa + "”. Puść: /muzyka graj " + nazwa);
            }
        }));
        return 1;
    }

    private static String pobierzPlik(URI uri) throws Exception {
        HttpClient http = HttpClient.newBuilder()
                .followRedirects(HttpClient.Redirect.NORMAL)
                .connectTimeout(Duration.ofSeconds(15))
                .build();
        HttpRequest req = HttpRequest.newBuilder(uri).timeout(Duration.ofMinutes(2))
                .header("User-Agent", "muzyka-mod").GET().build();
        HttpResponse<InputStream> res = http.send(req, HttpResponse.BodyHandlers.ofInputStream());
        if (res.statusCode() / 100 != 2) {
            res.body().close();
            throw new IOException("serwer odpowiedział " + res.statusCode());
        }
        String typ = res.headers().firstValue("Content-Type").orElse("").toLowerCase();
        String sciezka = res.uri().getPath() == null ? "" : res.uri().getPath();
        String nazwa = URLDecoder.decode(sciezka.substring(sciezka.lastIndexOf('/') + 1), StandardCharsets.UTF_8)
                .replaceAll("[\\\\/:*?\"<>|]", "_").trim();
        if (!Dekoder.obslugiwany(nazwa)) {
            String rozszerzenie;
            if (typ.contains("mpeg") || typ.contains("mp3")) {
                rozszerzenie = ".mp3";
            } else if (typ.contains("wav")) {
                rozszerzenie = ".wav";
            } else {
                res.body().close();
                throw new IOException("to nie jest plik MP3 ani WAV (" + (typ.isEmpty() ? "nieznany typ" : typ) + ")");
            }
            if (nazwa.isEmpty()) {
                nazwa = "utwor-" + System.currentTimeMillis();
            }
            nazwa += rozszerzenie;
        }
        Path cel = MuzykaMod.folder().resolve(nazwa);
        Path tymczasowy = MuzykaMod.folder().resolve(nazwa + ".pobieranie");
        long razem = 0;
        try (InputStream in = res.body(); OutputStream out = Files.newOutputStream(tymczasowy)) {
            byte[] buf = new byte[64 * 1024];
            int n;
            while ((n = in.read(buf)) > 0) {
                razem += n;
                if (razem > MAX_POBIERANIE) {
                    throw new IOException("plik większy niż 100 MB");
                }
                out.write(buf, 0, n);
            }
        } catch (IOException e) {
            Files.deleteIfExists(tymczasowy);
            throw e;
        }
        Files.move(tymczasowy, cel, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        return nazwa;
    }
}
