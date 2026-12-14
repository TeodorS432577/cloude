package pl.muzyka;

import com.sun.jna.Callback;
import com.sun.jna.CallbackReference;
import com.sun.jna.Function;
import com.sun.jna.Library;
import com.sun.jna.Memory;
import com.sun.jna.Native;
import com.sun.jna.Platform;
import com.sun.jna.Pointer;
import com.sun.jna.WString;
import com.sun.jna.ptr.IntByReference;
import com.sun.jna.ptr.PointerByReference;
import com.sun.jna.win32.StdCallLibrary;

import java.util.Locale;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Nagrywanie tego, co leci z głośników (Windows, WASAPI loopback) – bez wirtualnego kabla.
 * Tryby: cały dźwięk komputera oprócz Minecrafta (żeby nie wysyłać głosów z voicechatu z powrotem)
 * albo tylko jeden program (np. Spotify).
 */
final class Wasapi implements AutoCloseable {
    /** Odbiera kolejne paczki dźwięku: próbki mono (float, skala 16-bit) i ich częstotliwość. */
    interface Odbiorca {
        void dzwiek(float[] mono, int ile, float hz);
    }

    private interface Ole32 extends StdCallLibrary {
        Ole32 I = Native.load("ole32", Ole32.class);

        int CoInitializeEx(Pointer reserved, int coInit);

        int CoCreateInstance(Pointer clsid, Pointer outer, int ctx, Pointer iid, PointerByReference out);

        void CoTaskMemFree(Pointer p);
    }

    private interface Mmdevapi extends StdCallLibrary {
        int ActivateAudioInterfaceAsync(WString path, Pointer iid, Pointer params, Pointer handler,
                                        PointerByReference op);
    }

    private interface Kernel32 extends StdCallLibrary {
        Kernel32 I = Native.load("kernel32", Kernel32.class);

        Pointer CreateEventW(Pointer attr, boolean manual, boolean initial, Pointer name);

        int WaitForSingleObject(Pointer h, int ms);

        boolean CloseHandle(Pointer h);
    }

    // --- interfejs zwrotny IActivateAudioInterfaceCompletionHandler ---
    public interface QI extends Callback {
        int invoke(Pointer self, Pointer riid, Pointer out);
    }

    public interface Ref extends Callback {
        int invoke(Pointer self);
    }

    public interface Completed extends Callback {
        int invoke(Pointer self, Pointer op);
    }

    private static final String CLSID_ENUMERATOR = "BCDE0395-E52F-467C-8E3D-C4579291692E";
    private static final String IID_ENUMERATOR = "A95664D2-9614-4F35-A746-DE8DB63617E6";
    private static final String IID_AUDIO_CLIENT = "1CB9AD4C-DBFA-4C32-B178-C2F568A703B2";
    private static final String IID_CAPTURE_CLIENT = "C8ADBD64-E71E-48A0-A4DE-185C395CD317";
    private static final String IID_UNKNOWN = "00000000-0000-0000-C000-000000000046";
    private static final String IID_COMPLETION = "41D949AB-9862-444A-80F6-C261334DA5EB";
    private static final String IID_AGILE = "94EA2B94-E9CC-49E0-C0FF-EE64CA8F5B90";

    private static final int CLSCTX_ALL = 0x17;
    private static final int STREAMFLAGS_LOOPBACK = 0x00020000;
    private static final int STREAMFLAGS_EVENTCALLBACK = 0x00040000;
    private static final int STREAMFLAGS_AUTOCONVERTPCM = 0x80000000;
    private static final int BUFFERFLAGS_SILENT = 0x2;

    private static final java.util.List<Object> TRZYMAJ = java.util.Collections.synchronizedList(new java.util.ArrayList<>());

    private Pointer klient;
    private Pointer przechwytywanie;
    private Pointer zdarzenie;
    private int kanaly;
    private float hz;
    private boolean zmiennoprzecinkowe;
    private int bity;
    private int blok;

    static boolean dostepne() {
        return Platform.isWindows();
    }

    /**
     * @param pid        proces, który nagrywać / pominąć; 0 = cały dźwięk głośników
     * @param tylkoTen   true = tylko ten proces (i jego potomne), false = wszystko oprócz niego
     */
    Wasapi(long pid, boolean tylkoTen) throws Exception {
        if (!dostepne()) {
            throw new Exception("nagrywanie głośników działa tylko na Windows");
        }
        int hr = Ole32.I.CoInitializeEx(null, 0); // COINIT_MULTITHREADED
        if (hr < 0 && hr != 0x80010106) { // RPC_E_CHANGED_MODE – już zainicjowane
            throw blad("CoInitializeEx", hr);
        }
        if (pid == 0) {
            otworzGlosniki();
        } else {
            otworzProces(pid, tylkoTen);
        }
    }

    // ---------- tryb 1: cały domyślny głośnik ----------
    private void otworzGlosniki() throws Exception {
        PointerByReference enumerator = new PointerByReference();
        sprawdz("CoCreateInstance", Ole32.I.CoCreateInstance(guid(CLSID_ENUMERATOR), null, CLSCTX_ALL,
                guid(IID_ENUMERATOR), enumerator));
        Pointer en = enumerator.getValue();
        try {
            PointerByReference urzadzenie = new PointerByReference();
            // GetDefaultAudioEndpoint(eRender, eConsole)
            sprawdz("GetDefaultAudioEndpoint", wywolaj(en, 4, 0, 0, urzadzenie));
            Pointer dev = urzadzenie.getValue();
            try {
                PointerByReference ac = new PointerByReference();
                sprawdz("Activate", wywolaj(dev, 3, guid(IID_AUDIO_CLIENT), CLSCTX_ALL, null, ac));
                klient = ac.getValue();
            } finally {
                zwolnij(dev);
            }
        } finally {
            zwolnij(en);
        }
        PointerByReference format = new PointerByReference();
        sprawdz("GetMixFormat", wywolaj(klient, 8, format));
        Pointer wfx = format.getValue();
        try {
            czytajFormat(wfx);
            // Initialize(shared, loopback, 200 ms, 0, format, null)
            sprawdz("Initialize", wywolaj(klient, 3, 0, STREAMFLAGS_LOOPBACK, 2_000_000L, 0L, wfx, null));
        } finally {
            Ole32.I.CoTaskMemFree(wfx);
        }
        uruchomPrzechwytywanie(false);
    }

    // ---------- tryb 2: jeden proces albo wszystko oprócz procesu (Windows 10 2004+) ----------
    private void otworzProces(long pid, boolean tylkoTen) throws Exception {
        Mmdevapi mmdev;
        try {
            mmdev = Native.load("mmdevapi", Mmdevapi.class);
        } catch (UnsatisfiedLinkError e) {
            throw new Exception("ten Windows nie obsługuje nagrywania pojedynczych programów");
        }
        // AUDIOCLIENT_ACTIVATION_PARAMS { type = PROCESS_LOOPBACK, { pid, mode } }
        Memory parametry = new Memory(12);
        parametry.setInt(0, 1);
        parametry.setInt(4, (int) pid);
        parametry.setInt(8, tylkoTen ? 0 : 1);
        // PROPVARIANT z VT_BLOB
        Memory wariant = new Memory(24);
        wariant.clear();
        wariant.setShort(0, (short) 65);
        wariant.setInt(8, 12);
        wariant.setPointer(16, parametry);

        CountDownLatch gotowe = new CountDownLatch(1);
        Memory iidUnknown = guid(IID_UNKNOWN);
        Memory iidCompletion = guid(IID_COMPLETION);
        Memory iidAgile = guid(IID_AGILE);
        Memory obiekt = new Memory(Native.POINTER_SIZE);
        QI qi = (self, riid, out) -> {
            byte[] r = riid.getByteArray(0, 16);
            if (rowne(r, iidUnknown) || rowne(r, iidCompletion) || rowne(r, iidAgile)) {
                out.setPointer(0, self);
                return 0;
            }
            out.setPointer(0, null);
            return 0x80004002; // E_NOINTERFACE
        };
        Ref ref = self -> 1;
        Completed koniec = (self, op) -> {
            gotowe.countDown();
            return 0;
        };
        Memory vtable = new Memory(4L * Native.POINTER_SIZE);
        vtable.setPointer(0, CallbackReference.getFunctionPointer(qi));
        vtable.setPointer(Native.POINTER_SIZE, CallbackReference.getFunctionPointer(ref));
        vtable.setPointer(2L * Native.POINTER_SIZE, CallbackReference.getFunctionPointer(ref));
        vtable.setPointer(3L * Native.POINTER_SIZE, CallbackReference.getFunctionPointer(koniec));
        obiekt.setPointer(0, vtable);

        PointerByReference operacja = new PointerByReference();
        sprawdz("ActivateAudioInterfaceAsync", mmdev.ActivateAudioInterfaceAsync(
                new WString("VAD\\Process_Loopback"), guid(IID_AUDIO_CLIENT), wariant, obiekt, operacja));
        Pointer op = operacja.getValue();
        try {
            if (!gotowe.await(5, TimeUnit.SECONDS)) {
                throw new Exception("Windows nie odpowiedział (ActivateAudioInterfaceAsync)");
            }
            IntByReference wynik = new IntByReference();
            PointerByReference ac = new PointerByReference();
            sprawdz("GetActivateResult", wywolaj(op, 3, wynik, ac));
            sprawdz("aktywacja", wynik.getValue());
            klient = ac.getValue();
        } finally {
            zwolnij(op);
            // Windows może jeszcze wywołać Release na obiekcie zwrotnym – nie pozwól GC go zwolnić
            TRZYMAJ.add(new Object[]{qi, ref, koniec, vtable, obiekt, parametry, wariant});
        }
        // tutaj GetMixFormat nie działa – podajemy własny format: PCM 16 bit, stereo, 48 kHz
        Memory wfx = new Memory(18);
        wfx.clear();
        wfx.setShort(0, (short) 1);
        wfx.setShort(2, (short) 2);
        wfx.setInt(4, 48000);
        wfx.setInt(8, 48000 * 4);
        wfx.setShort(12, (short) 4);
        wfx.setShort(14, (short) 16);
        czytajFormat(wfx);
        sprawdz("Initialize", wywolaj(klient, 3, 0,
                STREAMFLAGS_LOOPBACK | STREAMFLAGS_EVENTCALLBACK | STREAMFLAGS_AUTOCONVERTPCM,
                2_000_000L, 0L, wfx, null));
        uruchomPrzechwytywanie(true);
    }

    private void uruchomPrzechwytywanie(boolean zdarzenia) throws Exception {
        if (zdarzenia) {
            zdarzenie = Kernel32.I.CreateEventW(null, false, false, null);
            sprawdz("SetEventHandle", wywolaj(klient, 13, zdarzenie));
        }
        PointerByReference cc = new PointerByReference();
        sprawdz("GetService", wywolaj(klient, 14, guid(IID_CAPTURE_CLIENT), cc));
        przechwytywanie = cc.getValue();
        sprawdz("Start", wywolaj(klient, 10));
    }

    private void czytajFormat(Pointer wfx) {
        int tag = wfx.getShort(0) & 0xFFFF;
        kanaly = wfx.getShort(2) & 0xFFFF;
        hz = wfx.getInt(4);
        blok = wfx.getShort(12) & 0xFFFF;
        bity = wfx.getShort(14) & 0xFFFF;
        if (tag == 0xFFFE) { // WAVEFORMATEXTENSIBLE – typ w SubFormat
            tag = wfx.getShort(24) & 0xFFFF;
        }
        zmiennoprzecinkowe = tag == 3;
    }

    /** Czeka na dźwięk i oddaje wszystko, co jest w buforze. Zwraca false, gdy trzeba skończyć. */
    void czytaj(Odbiorca odbiorca) throws Exception {
        if (zdarzenie != null) {
            Kernel32.I.WaitForSingleObject(zdarzenie, 100);
        } else {
            Thread.sleep(10);
        }
        IntByReference pakiet = new IntByReference();
        sprawdz("GetNextPacketSize", wywolaj(przechwytywanie, 5, pakiet));
        while (pakiet.getValue() > 0) {
            PointerByReference dane = new PointerByReference();
            IntByReference ramek = new IntByReference();
            IntByReference flagi = new IntByReference();
            sprawdz("GetBuffer", wywolaj(przechwytywanie, 3, dane, ramek, flagi, null, null));
            int n = ramek.getValue();
            float[] mono = new float[n];
            if ((flagi.getValue() & BUFFERFLAGS_SILENT) == 0 && n > 0) {
                byte[] b = dane.getValue().getByteArray(0, n * blok);
                int bajty = bity / 8;
                for (int i = 0; i < n; i++) {
                    float suma = 0;
                    for (int k = 0; k < kanaly; k++) {
                        int p = i * blok + k * bajty;
                        suma += probka(b, p);
                    }
                    mono[i] = suma / kanaly;
                }
            }
            sprawdz("ReleaseBuffer", wywolaj(przechwytywanie, 4, n));
            if (n > 0) {
                odbiorca.dzwiek(mono, n, hz);
            }
            sprawdz("GetNextPacketSize", wywolaj(przechwytywanie, 5, pakiet));
        }
    }

    private float probka(byte[] b, int p) {
        if (zmiennoprzecinkowe && bity == 32) {
            int v = (b[p] & 0xFF) | (b[p + 1] & 0xFF) << 8 | (b[p + 2] & 0xFF) << 16 | b[p + 3] << 24;
            return Float.intBitsToFloat(v) * 32767f;
        }
        return switch (bity) {
            case 16 -> (short) ((b[p] & 0xFF) | (b[p + 1] << 8));
            case 24 -> ((b[p] & 0xFF) | (b[p + 1] & 0xFF) << 8 | b[p + 2] << 16) / 256f;
            case 32 -> ((b[p] & 0xFF) | (b[p + 1] & 0xFF) << 8 | (b[p + 2] & 0xFF) << 16 | b[p + 3] << 24) / 65536f;
            default -> 0;
        };
    }

    @Override
    public void close() {
        if (klient != null) {
            wywolaj(klient, 11); // Stop
        }
        zwolnij(przechwytywanie);
        zwolnij(klient);
        przechwytywanie = null;
        klient = null;
        if (zdarzenie != null) {
            Kernel32.I.CloseHandle(zdarzenie);
            zdarzenie = null;
        }
    }

    // ---------- pomocnicze COM ----------
    private static int wywolaj(Pointer obiekt, int indeks, Object... arg) {
        Pointer vtable = obiekt.getPointer(0);
        Function f = Function.getFunction(vtable.getPointer((long) indeks * Native.POINTER_SIZE),
                Function.ALT_CONVENTION);
        Object[] wszystkie = new Object[arg.length + 1];
        wszystkie[0] = obiekt;
        System.arraycopy(arg, 0, wszystkie, 1, arg.length);
        return f.invokeInt(wszystkie);
    }

    private static void zwolnij(Pointer obiekt) {
        if (obiekt != null) {
            wywolaj(obiekt, 2);
        }
    }

    private static void sprawdz(String co, int hr) throws Exception {
        if (hr < 0) {
            throw blad(co, hr);
        }
    }

    private static Exception blad(String co, int hr) {
        return new Exception(co + " nie powiódł się (0x" + Integer.toHexString(hr).toUpperCase(Locale.ROOT) + ")");
    }

    private static boolean rowne(byte[] a, Memory b) {
        return java.util.Arrays.equals(a, b.getByteArray(0, 16));
    }

    /** GUID w układzie Windows (pierwsze trzy pola little-endian). */
    static Memory guid(String s) {
        String h = s.replace("-", "");
        Memory m = new Memory(16);
        m.setInt(0, (int) Long.parseLong(h.substring(0, 8), 16));
        m.setShort(4, (short) Integer.parseInt(h.substring(8, 12), 16));
        m.setShort(6, (short) Integer.parseInt(h.substring(12, 16), 16));
        for (int i = 0; i < 8; i++) {
            m.setByte(8 + i, (byte) Integer.parseInt(h.substring(16 + 2 * i, 18 + 2 * i), 16));
        }
        return m;
    }
}
