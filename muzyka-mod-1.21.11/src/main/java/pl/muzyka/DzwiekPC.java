package pl.muzyka;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.DataLine;
import javax.sound.sampled.Line;
import javax.sound.sampled.Mixer;
import javax.sound.sampled.SourceDataLine;
import javax.sound.sampled.TargetDataLine;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;

/**
 * Przechwytuje dźwięk z komputera i oddaje go ramkami po 20 ms do miksowania z mikrofonem voicechatu.
 * Źródła: to, co leci z głośników (Windows), tylko Spotify (Windows) albo urządzenie nagrywania.
 * Działa tylko po stronie klienta.
 */
public final class DzwiekPC {
    public enum Zrodlo {
        GLOSNIK("głośnik – cały dźwięk komputera oprócz Minecrafta"),
        SPOTIFY("tylko Spotify"),
        URZADZENIE("urządzenie nagrywania");

        public final String opis;

        Zrodlo(String opis) {
            this.opis = opis;
        }
    }

    private static final int RAMKA = 960;
    /** Maksymalne opóźnienie w buforze: 0,3 s. */
    private static final int BUFOR = Dekoder.CZESTOTLIWOSC * 3 / 10;

    private static final float[] PROBKI = new float[BUFOR * 2];
    private static int odczyt, zapis, ile;
    private static double faza;
    private static boolean czeka = true;

    public static volatile int glosnosc = 100;
    public static volatile boolean odsluch = false;
    public static volatile Zrodlo zrodlo = Wasapi.dostepne() ? Zrodlo.GLOSNIK : Zrodlo.URZADZENIE;
    private static volatile String urzadzenie;
    private static volatile Thread watek;
    private static volatile boolean dziala;
    /** Ostatni błąd przechwytywania (do pokazania graczowi). */
    public static volatile String blad;

    private DzwiekPC() {}

    /** Urządzenia, z których da się nagrywać. */
    public static List<String> urzadzenia() {
        List<String> wynik = new ArrayList<>();
        for (Mixer.Info info : AudioSystem.getMixerInfo()) {
            Mixer m = AudioSystem.getMixer(info);
            if (m.getTargetLineInfo(new Line.Info(TargetDataLine.class)).length > 0) {
                wynik.add(info.getName());
            }
        }
        return wynik;
    }

    public static String urzadzenie() {
        return urzadzenie;
    }

    public static void ustawUrzadzenie(String nazwa) {
        urzadzenie = nazwa;
        ustawZrodlo(Zrodlo.URZADZENIE);
    }

    public static void ustawZrodlo(Zrodlo z) {
        zrodlo = z;
        if (dziala) {
            stop();
            start();
        }
    }

    public static boolean dziala() {
        return dziala;
    }

    public static synchronized void start() {
        if (dziala) {
            return;
        }
        dziala = true;
        blad = null;
        Zrodlo z = zrodlo;
        watek = new Thread(() -> {
            try {
                if (z == Zrodlo.URZADZENIE) {
                    petlaUrzadzenie();
                } else {
                    petlaGlosnik(z);
                }
            } catch (Throwable e) {
                blad = e.getMessage() != null ? e.getMessage() : e.toString();
                MuzykaMod.LOG.warn("Przechwytywanie dźwięku nie działa", e);
            } finally {
                dziala = false;
            }
        }, "muzyka-przechwytywanie");
        watek.setDaemon(true);
        watek.start();
    }

    public static synchronized void stop() {
        dziala = false;
        Thread t = watek;
        if (t != null) {
            try {
                t.join(1500);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
        watek = null;
        synchronized (PROBKI) {
            odczyt = zapis = ile = 0;
            faza = 0;
        }
    }

    /** Czeka chwilę i mówi, czy przechwytywanie wystartowało (null) albo jaki był błąd. */
    public static String sprawdzStart() {
        for (int i = 0; i < 20 && dziala && blad == null; i++) {
            try {
                Thread.sleep(25);
            } catch (InterruptedException e) {
                break;
            }
        }
        return blad;
    }

    // ---------- głośnik / Spotify (Windows WASAPI) ----------
    private static void petlaGlosnik(Zrodlo z) throws Exception {
        long pid;
        boolean tylkoTen;
        if (z == Zrodlo.SPOTIFY) {
            pid = pidSpotify().orElseThrow(() -> new Exception("Spotify nie jest uruchomiony (aplikacja na komputer)"));
            tylkoTen = true;
        } else {
            pid = ProcessHandle.current().pid(); // wszystko oprócz Minecrafta – bez echa z voicechatu
            tylkoTen = false;
        }
        Wasapi w;
        try {
            w = new Wasapi(pid, tylkoTen);
        } catch (Exception e) {
            if (z != Zrodlo.GLOSNIK) {
                throw e;
            }
            // starszy Windows: cały głośnik (razem z dźwiękiem gry)
            MuzykaMod.LOG.warn("Nagrywanie bez Minecrafta niedostępne ({}), nagrywam cały głośnik", e.getMessage());
            w = new Wasapi(0, false);
        }
        try (Wasapi wasapi = w) {
            while (dziala) {
                wasapi.czytaj(DzwiekPC::wpisz);
            }
        }
    }

    private static Optional<Long> pidSpotify() {
        return ProcessHandle.allProcesses()
                .filter(DzwiekPC::toSpotify)
                .filter(p -> p.parent().map(r -> !toSpotify(r)).orElse(true)) // główny proces
                .map(ProcessHandle::pid)
                .findFirst();
    }

    private static boolean toSpotify(ProcessHandle p) {
        return p.info().command()
                .map(c -> c.toLowerCase(Locale.ROOT).endsWith("spotify.exe"))
                .orElse(false);
    }

    // ---------- urządzenie nagrywania (Java Sound) ----------
    private static TargetDataLine otworz(AudioFormat[] formatOut) throws Exception {
        Mixer mixer = null;
        String nazwa = urzadzenie;
        if (nazwa != null) {
            for (Mixer.Info info : AudioSystem.getMixerInfo()) {
                if (info.getName().equals(nazwa)) {
                    mixer = AudioSystem.getMixer(info);
                }
            }
            if (mixer == null) {
                throw new Exception("nie ma urządzenia „" + nazwa + "”");
            }
        }
        float[] czestotliwosci = {48000f, 44100f};
        int[] kanaly = {2, 1};
        for (float hz : czestotliwosci) {
            for (int k : kanaly) {
                AudioFormat f = new AudioFormat(hz, 16, k, true, false);
                DataLine.Info info = new DataLine.Info(TargetDataLine.class, f);
                try {
                    TargetDataLine linia = mixer != null
                            ? (TargetDataLine) mixer.getLine(info)
                            : (TargetDataLine) AudioSystem.getLine(info);
                    linia.open(f, (int) (hz * k * 2 / 10));
                    formatOut[0] = f;
                    return linia;
                } catch (Exception ignored) {
                    // spróbuj następnego formatu
                }
            }
        }
        throw new Exception("urządzenie nie obsługuje nagrywania 44,1/48 kHz 16 bit");
    }

    private static void petlaUrzadzenie() throws Exception {
        AudioFormat[] f = new AudioFormat[1];
        TargetDataLine linia = otworz(f);
        SourceDataLine glosniki = null;
        try {
            AudioFormat format = f[0];
            int kanaly = format.getChannels();
            linia.start();
            byte[] buf = new byte[(int) (format.getSampleRate() / 50) * kanaly * 2];
            while (dziala) {
                int n = linia.read(buf, 0, buf.length);
                if (n <= 0) {
                    continue;
                }
                int ramek = n / (2 * kanaly);
                float[] mono = new float[ramek];
                for (int i = 0; i < ramek; i++) {
                    int suma = 0;
                    for (int k = 0; k < kanaly; k++) {
                        int p = (i * kanaly + k) * 2;
                        suma += (short) ((buf[p] & 0xFF) | (buf[p + 1] << 8));
                    }
                    mono[i] = (float) suma / kanaly;
                }
                wpisz(mono, ramek, format.getSampleRate());
                if (odsluch) {
                    if (glosniki == null) {
                        glosniki = AudioSystem.getSourceDataLine(format);
                        glosniki.open(format);
                        glosniki.start();
                    }
                    glosniki.write(buf, 0, n);
                } else if (glosniki != null) {
                    glosniki.close();
                    glosniki = null;
                }
            }
        } finally {
            linia.close();
            if (glosniki != null) {
                glosniki.close();
            }
        }
    }

    // ---------- bufor 48 kHz ----------
    /** Przelicza paczkę na 48 kHz (liniowo) i dokłada do bufora. */
    private static void wpisz(float[] mono, int ramek, float hz) {
        if (ramek <= 0) {
            return;
        }
        double krok = hz / Dekoder.CZESTOTLIWOSC;
        synchronized (PROBKI) {
            while (faza < ramek) {
                int a = (int) faza;
                int b = Math.min(a + 1, ramek - 1);
                double t = faza - a;
                float v = (float) (mono[a] * (1 - t) + mono[b] * t);
                if (ile == PROBKI.length) { // bufor pełny – wyrzuć najstarsze
                    odczyt = (odczyt + 1) % PROBKI.length;
                    ile--;
                }
                PROBKI[zapis] = v;
                zapis = (zapis + 1) % PROBKI.length;
                ile++;
                faza += krok;
            }
            faza -= ramek;
            // trzymaj małe opóźnienie
            while (ile > BUFOR) {
                odczyt = (odczyt + 1) % PROBKI.length;
                ile--;
            }
        }
    }

    /** Kolejna ramka 20 ms do dołożenia do mikrofonu albo null, gdy nic nie gra. */
    public static short[] ramka() {
        if (!dziala) {
            return null;
        }
        short[] r = new short[RAMKA];
        float g = glosnosc / 100f;
        boolean cisza = true;
        synchronized (PROBKI) {
            // mały zapas (60 ms), żeby nie przerywało, gdy Windows poda dźwięk nierówno
            if (ile < RAMKA) {
                czeka = true;
                return null;
            }
            if (czeka && ile < 3 * RAMKA) {
                return null;
            }
            czeka = false;
            for (int i = 0; i < RAMKA; i++) {
                int v = Math.round(PROBKI[odczyt] * g);
                odczyt = (odczyt + 1) % PROBKI.length;
                r[i] = (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, v));
                if (r[i] > 8 || r[i] < -8) {
                    cisza = false;
                }
            }
            ile -= RAMKA;
        }
        return cisza ? null : r;
    }
}
