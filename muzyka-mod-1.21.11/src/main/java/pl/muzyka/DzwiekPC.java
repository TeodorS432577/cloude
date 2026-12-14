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

/**
 * Przechwytuje dźwięk z urządzenia nagrywającego (np. wirtualny kabel VB-Cable, na który
 * puszczony jest Spotify) i oddaje go ramkami po 20 ms do miksowania z mikrofonem voicechatu.
 * Działa tylko po stronie klienta.
 */
public final class DzwiekPC {
    private static final int RAMKA = 960;
    /** Maksymalne opóźnienie w buforze: 0,3 s. */
    private static final int BUFOR = Dekoder.CZESTOTLIWOSC * 3 / 10;

    private static final float[] PROBKI = new float[BUFOR * 2];
    private static int odczyt, zapis, ile;

    public static volatile int glosnosc = 100;
    public static volatile boolean odsluch = false;
    private static volatile String urzadzenie;
    private static volatile Thread watek;
    private static volatile boolean dziala;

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
        watek = new Thread(DzwiekPC::petla, "muzyka-przechwytywanie");
        watek.setDaemon(true);
        watek.start();
    }

    public static synchronized void stop() {
        dziala = false;
        Thread t = watek;
        if (t != null) {
            t.interrupt();
            try {
                t.join(1000);
            } catch (InterruptedException ignored) {
                Thread.currentThread().interrupt();
            }
        }
        watek = null;
        synchronized (PROBKI) {
            odczyt = zapis = ile = 0;
        }
    }

    /** Ostatni błąd przechwytywania (do pokazania graczowi). */
    public static volatile String blad;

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

    private static void petla() {
        TargetDataLine linia = null;
        SourceDataLine glosniki = null;
        try {
            AudioFormat[] f = new AudioFormat[1];
            linia = otworz(f);
            AudioFormat format = f[0];
            int kanaly = format.getChannels();
            double krok = format.getSampleRate() / Dekoder.CZESTOTLIWOSC;
            linia.start();
            blad = null;
            byte[] buf = new byte[(int) (format.getSampleRate() / 50) * kanaly * 2];
            float poprzednia = 0;
            double faza = 0;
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
                // przeliczenie na 48 kHz (liniowo, z ciągłością między paczkami)
                List<Float> wyjscie = new ArrayList<>();
                while (faza < ramek) {
                    int a = (int) Math.floor(faza);
                    float va = a < 0 ? poprzednia : mono[a];
                    float vb = a + 1 < ramek ? mono[a + 1] : mono[ramek - 1];
                    double t = faza - a;
                    wyjscie.add((float) (va * (1 - t) + vb * t));
                    faza += krok;
                }
                faza -= ramek;
                poprzednia = mono[ramek - 1];
                synchronized (PROBKI) {
                    for (float v : wyjscie) {
                        if (ile == PROBKI.length) { // bufor pełny – wyrzuć najstarsze
                            odczyt = (odczyt + 1) % PROBKI.length;
                            ile--;
                        }
                        PROBKI[zapis] = v;
                        zapis = (zapis + 1) % PROBKI.length;
                        ile++;
                    }
                    // trzymaj małe opóźnienie
                    while (ile > BUFOR) {
                        odczyt = (odczyt + 1) % PROBKI.length;
                        ile--;
                    }
                }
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
        } catch (Exception e) {
            blad = e.getMessage() != null ? e.getMessage() : e.toString();
            MuzykaMod.LOG.warn("Przechwytywanie dźwięku nie działa", e);
            dziala = false;
        } finally {
            if (linia != null) {
                linia.close();
            }
            if (glosniki != null) {
                glosniki.close();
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
            if (ile < RAMKA) {
                return null;
            }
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
