package pl.muzyka;

import de.maxhenkel.voicechat.api.VoicechatServerApi;
import de.maxhenkel.voicechat.api.mp3.Mp3Decoder;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;

/** Zamienia plik MP3/WAV na dźwięk w formacie voicechatu: 48 kHz, mono, 16 bit. */
public final class Dekoder {
    public static final int CZESTOTLIWOSC = 48000;
    /** Najdłuższy utwór: 20 minut. */
    private static final long MAX_PROBEK = 20L * 60 * CZESTOTLIWOSC;

    private Dekoder() {}

    public static boolean obslugiwany(String nazwa) {
        String n = nazwa.toLowerCase(Locale.ROOT);
        return n.endsWith(".mp3") || n.endsWith(".wav") || n.endsWith(".aiff") || n.endsWith(".aif") || n.endsWith(".au");
    }

    public static short[] wczytaj(Path plik, VoicechatServerApi api) throws Exception {
        String n = plik.getFileName().toString().toLowerCase(Locale.ROOT);
        if (n.endsWith(".mp3")) {
            return mp3(plik, api);
        }
        return wav(plik);
    }

    private static short[] mp3(Path plik, VoicechatServerApi api) throws Exception {
        try (InputStream in = new BufferedInputStream(Files.newInputStream(plik))) {
            Mp3Decoder dec = api.createMp3Decoder(in);
            if (dec == null) {
                throw new IOException("voicechat nie ma dekodera MP3 na tym systemie – użyj pliku WAV");
            }
            short[] probki = dec.decode();
            AudioFormat f = dec.getAudioFormat();
            return doFormatu(probki, Math.max(1, f.getChannels()), Math.round(f.getSampleRate()));
        }
    }

    private static short[] wav(Path plik) throws Exception {
        try (AudioInputStream zrodlo = AudioSystem.getAudioInputStream(plik.toFile())) {
            AudioFormat f = zrodlo.getFormat();
            int kanaly = Math.max(1, f.getChannels());
            AudioFormat pcm = new AudioFormat(AudioFormat.Encoding.PCM_SIGNED, f.getSampleRate(), 16,
                    kanaly, kanaly * 2, f.getSampleRate(), false);
            try (AudioInputStream in = AudioSystem.getAudioInputStream(pcm, zrodlo)) {
                byte[] b = in.readAllBytes();
                short[] s = new short[b.length / 2];
                for (int i = 0; i < s.length; i++) {
                    s[i] = (short) ((b[2 * i] & 0xFF) | (b[2 * i + 1] << 8));
                }
                return doFormatu(s, kanaly, Math.round(f.getSampleRate()));
            }
        }
    }

    /** Miksuje kanały do mono i przelicza częstotliwość na 48 kHz (interpolacja liniowa). */
    static short[] doFormatu(short[] probki, int kanaly, int czestotliwosc) throws IOException {
        int ramek = probki.length / kanaly;
        float[] mono = new float[ramek];
        for (int i = 0; i < ramek; i++) {
            int suma = 0;
            for (int k = 0; k < kanaly; k++) {
                suma += probki[i * kanaly + k];
            }
            mono[i] = (float) suma / kanaly;
        }
        if (czestotliwosc <= 0) {
            czestotliwosc = CZESTOTLIWOSC;
        }
        long dlugosc = (long) ramek * CZESTOTLIWOSC / czestotliwosc;
        if (dlugosc > MAX_PROBEK) {
            throw new IOException("utwór jest za długi (max 20 minut)");
        }
        short[] wynik = new short[(int) dlugosc];
        double krok = (double) czestotliwosc / CZESTOTLIWOSC;
        for (int i = 0; i < wynik.length; i++) {
            double poz = i * krok;
            int a = (int) poz;
            int b = Math.min(a + 1, ramek - 1);
            double t = poz - a;
            double v = mono[a] * (1 - t) + mono[b] * t;
            wynik[i] = (short) Math.max(Short.MIN_VALUE, Math.min(Short.MAX_VALUE, Math.round(v)));
        }
        return wynik;
    }
}
