package pl.pvphud.launcher;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.util.Properties;

/** Ustawienia launchera zapisywane w ~/.nonclient-launcher.properties. */
public final class Settings {
    private static final File FILE = new File(System.getProperty("user.home", "."), ".nonclient-launcher.properties");
    private final Properties p = new Properties();

    public Settings() {
        if (FILE.isFile()) {
            try (InputStream in = new FileInputStream(FILE)) {
                p.load(in);
            } catch (Exception ignored) {
                // brak lub uszkodzony plik – domyślne ustawienia
            }
        }
    }

    public File minecraftDir() {
        String s = p.getProperty("minecraftDir");
        return s != null ? new File(s) : Installer.defaultMinecraftDir();
    }

    public void setMinecraftDir(File f) {
        p.setProperty("minecraftDir", f.getAbsolutePath());
    }

    public int ram() {
        try {
            return Math.max(1, Math.min(16, Integer.parseInt(p.getProperty("ram", "4"))));
        } catch (NumberFormatException e) {
            return 4;
        }
    }

    public void setRam(int gb) {
        p.setProperty("ram", String.valueOf(gb));
    }

    public boolean openLauncher() {
        return Boolean.parseBoolean(p.getProperty("openLauncher", "true"));
    }

    public void setOpenLauncher(boolean b) {
        p.setProperty("openLauncher", String.valueOf(b));
    }

    public boolean fullFabricApi() {
        return Boolean.parseBoolean(p.getProperty("fullFabricApi", "false"));
    }

    public void setFullFabricApi(boolean b) {
        p.setProperty("fullFabricApi", String.valueOf(b));
    }

    public String lastVersion() {
        return p.getProperty("lastVersion", "");
    }

    public void setLastVersion(String v) {
        p.setProperty("lastVersion", v);
    }

    public void save() {
        try (OutputStream out = new FileOutputStream(FILE)) {
            p.store(out, "NonClient Launcher");
        } catch (Exception ignored) {
            // nie udało się zapisać – nic poważnego
        }
    }
}
