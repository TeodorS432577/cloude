package pl.pvphud.launcher;

import javax.swing.SwingUtilities;
import java.io.File;
import java.util.List;

/**
 * NonClient Launcher. Bez argumentów otwiera okno.
 * Tryb tekstowy: --list albo --install <wersja> [--dir <folder .minecraft>] [--ram <GB>] [--fabric-api] [--no-launch]
 */
public final class Main {
    private Main() {
    }

    public static void main(String[] args) throws Exception {
        List<Installer.Target> targets = Installer.targets();
        if (args.length > 0) {
            cli(args, targets);
            return;
        }
        System.setProperty("awt.useSystemAAFontSettings", "on");
        Ui.load();
        SwingUtilities.invokeLater(() -> new LauncherFrame(targets).setVisible(true));
    }

    private static void cli(String[] args, List<Installer.Target> targets) throws Exception {
        String version = null;
        File dir = Installer.defaultMinecraftDir();
        int ram = 4;
        boolean api = false, launch = true;
        for (int i = 0; i < args.length; i++) {
            switch (args[i]) {
                case "--list":
                    for (Installer.Target t : targets) System.out.println(t.mc + "  (" + t.modJar + ")");
                    return;
                case "--install": version = args[++i]; break;
                case "--dir": dir = new File(args[++i]); break;
                case "--ram": ram = Integer.parseInt(args[++i]); break;
                case "--fabric-api": api = true; break;
                case "--no-launch": launch = false; break;
                default:
                    System.err.println("Nieznana opcja: " + args[i]);
                    System.exit(2);
            }
        }
        Installer.Target target = null;
        for (Installer.Target t : targets) if (t.mc.equals(version)) target = t;
        if (target == null) {
            System.err.println("Nieobsługiwana wersja: " + version + " (zobacz --list)");
            System.exit(2);
        }
        String profile = Installer.install(dir, target, ram, api, new Installer.Progress() {
            public void status(String s) {
                System.out.println(s);
            }

            public void progress(double f) {
            }
        });
        System.out.println("Profil: " + profile);
        if (launch && !Installer.openOfficialLauncher()) System.out.println("Nie znaleziono Minecraft Launchera.");
    }
}
