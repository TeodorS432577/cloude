package pl.muzyka;

import de.maxhenkel.voicechat.api.VoicechatConnection;
import de.maxhenkel.voicechat.api.VoicechatServerApi;
import de.maxhenkel.voicechat.api.audiochannel.AudioChannel;
import de.maxhenkel.voicechat.api.audiochannel.AudioPlayer;
import de.maxhenkel.voicechat.api.audiochannel.EntityAudioChannel;
import de.maxhenkel.voicechat.api.audiochannel.LocationalAudioChannel;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

/** Puszcza utwory przez kanały audio Simple Voice Chat. */
public final class Odtwarzacz {
    /** Klucz źródła "dla wszystkich" (radio). */
    public static final UUID WSZYSCY = new UUID(0, 0);
    /** Próbek w jednej ramce voicechatu (20 ms przy 48 kHz). */
    private static final int RAMKA = 960;

    /** Ustawienia gracza; zmiany działają od razu, także w trakcie utworu. */
    public static final class Ustawienia {
        public volatile int glosnosc = 100;
        public volatile int zasieg = 48;
        public volatile boolean petla = false;
    }

    /** Jedno grające źródło: utwór i jego kanały (radio ma po jednym kanale na gracza). */
    public static final class Zrodlo {
        public final String utwor;
        public final String tryb;
        final List<AudioChannel> kanaly = new ArrayList<>();
        final List<AudioPlayer> gracze = new ArrayList<>();

        Zrodlo(String utwor, String tryb) {
            this.utwor = utwor;
            this.tryb = tryb;
        }

        void stop() {
            for (AudioPlayer p : gracze) {
                p.stopPlaying();
            }
        }
    }

    private static final Map<UUID, Zrodlo> AKTYWNE = new ConcurrentHashMap<>();
    private static final Map<UUID, Ustawienia> USTAWIENIA = new ConcurrentHashMap<>();

    private Odtwarzacz() {}

    public static Ustawienia ustawienia(UUID gracz) {
        return USTAWIENIA.computeIfAbsent(gracz, k -> new Ustawienia());
    }

    public static Map<UUID, Zrodlo> aktywne() {
        return AKTYWNE;
    }

    /** Muzyka leci od gracza i idzie razem z nim. */
    public static void zGracza(VoicechatServerApi api, ServerPlayerEntity gracz, String utwor, short[] dane) {
        Ustawienia u = ustawienia(gracz.getUuid());
        EntityAudioChannel kanal = api.createEntityAudioChannel(UUID.randomUUID(), api.fromEntity(gracz));
        if (kanal == null) {
            throw new IllegalStateException("voicechat nie utworzył kanału");
        }
        kanal.setDistance(u.zasieg);
        uruchom(api, gracz.getUuid(), new Zrodlo(utwor, "od gracza"), List.of(kanal), dane, u);
    }

    /** Głośnik postawiony w miejscu, gdzie stoi gracz – zostaje tam, gdy gracz odejdzie. */
    public static void glosnik(VoicechatServerApi api, ServerPlayerEntity gracz, String utwor, short[] dane) {
        Ustawienia u = ustawienia(gracz.getUuid());
        LocationalAudioChannel kanal = api.createLocationalAudioChannel(UUID.randomUUID(),
                api.fromServerLevel(gracz.getEntityWorld()),
                api.createPosition(gracz.getX(), gracz.getEyeY(), gracz.getZ()));
        if (kanal == null) {
            throw new IllegalStateException("voicechat nie utworzył kanału");
        }
        kanal.setDistance(u.zasieg);
        uruchom(api, gracz.getUuid(), new Zrodlo(utwor, "głośnik"), List.of(kanal), dane, u);
    }

    /** Radio: każdy gracz z voicechatem słyszy utwór tak samo głośno, gdziekolwiek jest. */
    public static int wszyscy(VoicechatServerApi api, MinecraftServer server, UUID kto, String utwor, short[] dane) {
        Ustawienia u = ustawienia(kto);
        List<AudioChannel> kanaly = new ArrayList<>();
        for (ServerPlayerEntity p : server.getPlayerManager().getPlayerList()) {
            VoicechatConnection polaczenie = api.getConnectionOf(p.getUuid());
            if (polaczenie == null || !polaczenie.isInstalled()) {
                continue;
            }
            AudioChannel kanal = api.createStaticAudioChannel(UUID.randomUUID(),
                    api.fromServerLevel(p.getEntityWorld()), polaczenie);
            if (kanal != null) {
                kanaly.add(kanal);
            }
        }
        if (!kanaly.isEmpty()) {
            uruchom(api, WSZYSCY, new Zrodlo(utwor, "dla wszystkich"), kanaly, dane, u);
        }
        return kanaly.size();
    }

    private static void uruchom(VoicechatServerApi api, UUID klucz, Zrodlo zrodlo, List<AudioChannel> kanaly,
                                short[] dane, Ustawienia u) {
        zatrzymaj(klucz);
        for (AudioChannel kanal : kanaly) {
            kanal.setCategory(MuzykaPlugin.KATEGORIA);
            AudioPlayer gracz = api.createAudioPlayer(kanal, api.createEncoder(), strumien(dane, u));
            zrodlo.kanaly.add(kanal);
            zrodlo.gracze.add(gracz);
        }
        AKTYWNE.put(klucz, zrodlo);
        for (AudioPlayer gracz : zrodlo.gracze) {
            gracz.setOnStopped(() -> {
                if (zrodlo.gracze.stream().allMatch(AudioPlayer::isStopped)) {
                    AKTYWNE.remove(klucz, zrodlo);
                }
            });
            gracz.startPlaying();
        }
    }

    /** Podaje kolejne ramki po 20 ms; null = koniec utworu. */
    private static Supplier<short[]> strumien(short[] dane, Ustawienia u) {
        int[] poz = {0};
        return () -> {
            if (poz[0] >= dane.length) {
                if (u.petla && dane.length > 0) {
                    poz[0] = 0;
                } else {
                    return null;
                }
            }
            short[] ramka = new short[RAMKA];
            int n = Math.min(RAMKA, dane.length - poz[0]);
            float g = u.glosnosc / 100f;
            for (int i = 0; i < n; i++) {
                int v = Math.round(dane[poz[0] + i] * g);
                ramka[i] = (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, v));
            }
            poz[0] += n;
            return ramka;
        };
    }

    /** Zmienia zasięg grającej muzyki gracza bez przerywania jej. */
    public static void odswiezZasieg(UUID gracz) {
        Zrodlo z = AKTYWNE.get(gracz);
        if (z == null) {
            return;
        }
        int zasieg = ustawienia(gracz).zasieg;
        for (AudioChannel k : z.kanaly) {
            if (k instanceof EntityAudioChannel e) {
                e.setDistance(zasieg);
            } else if (k instanceof LocationalAudioChannel l) {
                l.setDistance(zasieg);
            }
        }
    }

    public static boolean zatrzymaj(UUID klucz) {
        Zrodlo z = AKTYWNE.remove(klucz);
        if (z == null) {
            return false;
        }
        z.stop();
        return true;
    }

    public static void zatrzymajWszystko() {
        for (UUID k : List.copyOf(AKTYWNE.keySet())) {
            zatrzymaj(k);
        }
    }
}
