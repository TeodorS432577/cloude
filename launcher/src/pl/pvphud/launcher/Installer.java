package pl.pvphud.launcher;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Base64;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Instalacja: Fabric Loader dla wybranej wersji gry, NonClient (i opcjonalnie pełne Fabric API)
 * do osobnego folderu gry oraz profil w oficjalnym Minecraft Launcherze.
 */
public final class Installer {
    public interface Progress {
        void status(String text);

        void progress(double fraction);
    }

    /** Wersja gry obsługiwana przez mod (z pliku versions.txt w launcherze). */
    public static final class Target {
        public final String mc;
        public final String fabricApi;
        public final String modJar;

        Target(String mc, String fabricApi, String modJar) {
            this.mc = mc;
            this.fabricApi = fabricApi;
            this.modJar = modJar;
        }

        @Override
        public String toString() {
            return mc;
        }
    }

    private static final String UA = "NonClient-Launcher/2.0";
    private static final String META = "https://meta.fabricmc.net/v2/versions/loader/";

    private Installer() {
    }

    public static List<Target> targets() throws IOException {
        List<Target> list = new ArrayList<Target>();
        String text = new String(readAll(resource("/versions.txt")), StandardCharsets.UTF_8);
        for (String line : text.split("\n")) {
            String[] p = line.trim().split(";");
            if (p.length == 3) list.add(new Target(p[0], p[1], p[2]));
        }
        return list;
    }

    public static File defaultMinecraftDir() {
        String os = System.getProperty("os.name", "").toLowerCase();
        String home = System.getProperty("user.home", ".");
        if (os.contains("win")) {
            String appData = System.getenv("APPDATA");
            return new File(appData != null ? appData : home, ".minecraft");
        }
        if (os.contains("mac")) return new File(home, "Library/Application Support/minecraft");
        return new File(home, ".minecraft");
    }

    public static File gameDir(File mcDir, String mc) {
        return new File(mcDir, "nonclient" + File.separator + mc);
    }

    public static File modsDir(File mcDir, String mc) {
        return new File(gameDir(mcDir, mc), "mods");
    }

    public static String profileKey(String mc) {
        return "nonclient-" + mc;
    }

    /** Instaluje wszystko i zwraca nazwę profilu w launcherze. */
    @SuppressWarnings("unchecked")
    public static String install(File mcDir, Target t, int ramGb, boolean fullFabricApi, Progress p) throws IOException {
        if (!mcDir.isDirectory() && !mcDir.mkdirs()) throw new IOException("Nie można utworzyć folderu " + mcDir);

        p.status("Szukam Fabric Loadera dla " + t.mc + "…");
        p.progress(0.05);
        List<Object> loaders = (List<Object>) Json.parse(getText(META + t.mc));
        String loader = null;
        for (Object o : loaders) {
            Map<String, Object> l = (Map<String, Object>) ((Map<String, Object>) o).get("loader");
            if (l != null && Boolean.TRUE.equals(l.get("stable"))) {
                loader = (String) l.get("version");
                break;
            }
        }
        if (loader == null && !loaders.isEmpty()) {
            loader = (String) ((Map<String, Object>) ((Map<String, Object>) loaders.get(0)).get("loader")).get("version");
        }
        if (loader == null) throw new IOException("Brak Fabric Loadera dla wersji " + t.mc);

        p.status("Pobieram profil Fabric " + loader + "…");
        p.progress(0.15);
        String profileJson = getText(META + t.mc + "/" + loader + "/profile/json");
        Map<String, Object> profile = (Map<String, Object>) Json.parse(profileJson);
        String versionId = (String) profile.get("id");
        File versionDir = new File(mcDir, "versions" + File.separator + versionId);
        if (!versionDir.isDirectory() && !versionDir.mkdirs()) throw new IOException("Nie można utworzyć " + versionDir);
        Files.write(new File(versionDir, versionId + ".json").toPath(), profileJson.getBytes(StandardCharsets.UTF_8));
        File dummyJar = new File(versionDir, versionId + ".jar");
        if (!dummyJar.exists()) dummyJar.createNewFile();

        File mods = modsDir(mcDir, t.mc);
        if (!mods.isDirectory() && !mods.mkdirs()) throw new IOException("Nie można utworzyć " + mods);
        File[] old = mods.listFiles();
        if (old != null) {
            for (File f : old) {
                String n = f.getName();
                if ((n.startsWith("pvphud-") || n.startsWith("nonclient-")) && n.endsWith(".jar")) f.delete();
                if (fullFabricApi && n.startsWith("fabric-api-") && n.endsWith(".jar")) f.delete();
            }
        }

        p.status("Kopiuję NonClient…");
        p.progress(0.3);
        Files.write(new File(mods, t.modJar).toPath(), readAll(resource("/mods/" + t.modJar)));

        if (fullFabricApi) {
            String url = "https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/" + t.fabricApi
                    + "/fabric-api-" + t.fabricApi + ".jar";
            p.status("Pobieram Fabric API " + t.fabricApi + "…");
            download(url, new File(mods, "fabric-api-" + t.fabricApi + ".jar"), p, 0.35, 0.85);
        }

        p.status("Dodaję profil do Minecraft Launchera…");
        p.progress(0.9);
        String name = "NonClient " + t.mc;
        boolean any = false;
        for (String file : new String[]{"launcher_profiles.json", "launcher_profiles_microsoft_store.json"}) {
            File f = new File(mcDir, file);
            if (f.isFile()) {
                writeProfile(f, t, versionId, name, ramGb);
                any = true;
            }
        }
        if (!any) writeProfile(new File(mcDir, "launcher_profiles.json"), t, versionId, name, ramGb);

        p.status("Gotowe: profil „" + name + "”");
        p.progress(1);
        return name;
    }

    @SuppressWarnings("unchecked")
    private static void writeProfile(File file, Target t, String versionId, String name, int ramGb) throws IOException {
        Map<String, Object> root;
        if (file.isFile()) {
            root = (Map<String, Object>) Json.parse(new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
        } else {
            root = new LinkedHashMap<String, Object>();
            root.put("settings", new LinkedHashMap<String, Object>());
            root.put("version", new Json.Num("3"));
        }
        Map<String, Object> profiles = (Map<String, Object>) root.get("profiles");
        if (profiles == null) {
            profiles = new LinkedHashMap<String, Object>();
            root.put("profiles", profiles);
        }
        String now = Instant.now().truncatedTo(java.time.temporal.ChronoUnit.MILLIS).toString();
        Map<String, Object> old = (Map<String, Object>) profiles.get(profileKey(t.mc));
        Map<String, Object> pr = new LinkedHashMap<String, Object>();
        pr.put("created", old != null && old.get("created") != null ? old.get("created") : now);
        pr.put("gameDir", gameDir(file.getParentFile(), t.mc).getAbsolutePath());
        pr.put("icon", "data:image/png;base64," + Base64.getEncoder().encodeToString(readAll(resource("/profile-icon.png"))));
        pr.put("javaArgs", "-Xmx" + ramGb + "G -XX:+UnlockExperimentalVMOptions -XX:+UseG1GC -XX:G1NewSizePercent=20"
                + " -XX:G1ReservePercent=20 -XX:MaxGCPauseMillis=50 -XX:G1HeapRegionSize=32M");
        pr.put("lastUsed", now);
        pr.put("lastVersionId", versionId);
        pr.put("name", name);
        pr.put("type", "custom");
        profiles.put(profileKey(t.mc), pr);
        Files.write(file.toPath(), Json.write(root).getBytes(StandardCharsets.UTF_8));
    }

    /** Próbuje otworzyć oficjalny Minecraft Launcher. Zwraca false, jeśli go nie znaleziono. */
    public static boolean openOfficialLauncher() {
        String os = System.getProperty("os.name", "").toLowerCase();
        try {
            if (os.contains("win")) {
                List<String> paths = new ArrayList<String>();
                String pf86 = System.getenv("ProgramFiles(x86)"), pf = System.getenv("ProgramFiles");
                if (pf86 != null) paths.add(pf86 + "\\Minecraft Launcher\\MinecraftLauncher.exe");
                if (pf != null) paths.add(pf + "\\Minecraft Launcher\\MinecraftLauncher.exe");
                paths.add("C:\\XboxGames\\Minecraft Launcher\\Content\\Minecraft.exe");
                for (String path : paths) {
                    if (new File(path).isFile()) {
                        new ProcessBuilder(path).start();
                        return true;
                    }
                }
                String local = System.getenv("LOCALAPPDATA");
                if (local != null && new File(local, "Packages\\Microsoft.4297127D64EC6_8wekyb3d8bbwe").isDirectory()) {
                    new ProcessBuilder("explorer.exe", "shell:AppsFolder\\Microsoft.4297127D64EC6_8wekyb3d8bbwe!Minecraft").start();
                    return true;
                }
                return false;
            }
            if (os.contains("mac")) {
                return new ProcessBuilder("open", "-a", "Minecraft").start().waitFor() == 0;
            }
            for (String cmd : new String[]{"minecraft-launcher", "/usr/bin/minecraft-launcher"}) {
                try {
                    new ProcessBuilder(cmd).start();
                    return true;
                } catch (IOException ignored) {
                    // spróbuj następnej ścieżki
                }
            }
        } catch (Exception e) {
            return false;
        }
        return false;
    }

    // ---------- sieć i pliki ----------

    static InputStream resource(String path) throws IOException {
        InputStream in = Installer.class.getResourceAsStream(path);
        if (in == null) throw new IOException("Brak pliku w launcherze: " + path);
        return in;
    }

    static byte[] readAll(InputStream in) throws IOException {
        try (InputStream i = in) {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            byte[] buf = new byte[16384];
            int n;
            while ((n = i.read(buf)) > 0) out.write(buf, 0, n);
            return out.toByteArray();
        }
    }

    private static HttpURLConnection open(String url) throws IOException {
        HttpURLConnection c = (HttpURLConnection) new URL(url).openConnection();
        c.setRequestProperty("User-Agent", UA);
        c.setConnectTimeout(15000);
        c.setReadTimeout(30000);
        int code = c.getResponseCode();
        if (code != 200) throw new IOException("Serwer odpowiedział " + code + " dla " + url);
        return c;
    }

    private static String getText(String url) throws IOException {
        return new String(readAll(open(url).getInputStream()), StandardCharsets.UTF_8);
    }

    private static void download(String url, File target, Progress p, double from, double to) throws IOException {
        HttpURLConnection c = open(url);
        long total = c.getContentLengthLong();
        File tmp = new File(target.getPath() + ".part");
        try (InputStream in = c.getInputStream(); OutputStream out = new FileOutputStream(tmp)) {
            byte[] buf = new byte[16384];
            long done = 0;
            int n;
            while ((n = in.read(buf)) > 0) {
                out.write(buf, 0, n);
                done += n;
                if (total > 0) p.progress(from + (to - from) * done / (double) total);
            }
        }
        if (target.exists()) target.delete();
        if (!tmp.renameTo(target)) throw new IOException("Nie można zapisać " + target);
    }
}
