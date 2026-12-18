package pl.pvphud.launcher;

import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.Rectangle;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Okno launchera: zakładki GRAJ / MODY / USTAWIENIA, rysowane w stylu menu moda. */
public class LauncherFrame extends JFrame {
    private static final int W = 960, H = 580, SIDE = 220, TITLE = 40;
    private static final int PLAY = 0, MODS = 1, SETTINGS = 2;

    private final Settings settings = new Settings();
    private final List<Installer.Target> targets;
    private Installer.Target selected;
    private int view = PLAY;

    private volatile String status = "Wybierz wersję gry i kliknij GRAJ.";
    private volatile double progress = 0;
    private volatile boolean busy;
    private volatile boolean failed;
    private int modsScroll;

    public LauncherFrame(List<Installer.Target> targets) {
        super("PvP HUD Launcher");
        this.targets = targets;
        for (Installer.Target t : targets) if (t.mc.equals(settings.lastVersion())) selected = t;
        if (selected == null && !targets.isEmpty()) selected = targets.get(targets.size() - 1);
        setUndecorated(true);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        if (Ui.logo != null) setIconImage(Ui.logo);
        Root root = new Root();
        root.setPreferredSize(new Dimension(W, H));
        setContentPane(root);
        pack();
        setLocationRelativeTo(null);
    }

    /** Wersje od najnowszej. */
    private List<Installer.Target> sortedTargets() {
        List<Installer.Target> l = new ArrayList<Installer.Target>(targets);
        java.util.Collections.reverse(l);
        return l;
    }

    // ---------- instalacja ----------

    private void play() {
        if (busy || selected == null) return;
        busy = true;
        failed = false;
        final Installer.Target t = selected;
        settings.setLastVersion(t.mc);
        settings.save();
        new Thread(() -> {
            try {
                String profile = Installer.install(settings.minecraftDir(), t, settings.ram(), settings.fullFabricApi(),
                        new Installer.Progress() {
                            public void status(String s) {
                                status = s;
                                repaintLater();
                            }

                            public void progress(double f) {
                                progress = f;
                                repaintLater();
                            }
                        });
                if (settings.openLauncher()) {
                    status = Installer.openOfficialLauncher()
                            ? "Otwieram Minecraft Launcher – wybierz profil „" + profile + "” i kliknij Graj."
                            : "Nie znalazłem Minecraft Launchera. Otwórz go sam i wybierz profil „" + profile + "”.";
                } else {
                    status = "Zainstalowano. W Minecraft Launcherze wybierz profil „" + profile + "”.";
                }
            } catch (Exception e) {
                failed = true;
                status = "Błąd: " + e.getMessage();
            } finally {
                busy = false;
                repaintLater();
            }
        }, "pvphud-install").start();
    }

    private void repaintLater() {
        SwingUtilities.invokeLater(this::repaint);
    }

    private File modsDir() {
        return selected == null ? null : Installer.modsDir(settings.minecraftDir(), selected.mc);
    }

    private void openFolder(File f) {
        try {
            if (!f.isDirectory()) f.mkdirs();
            Desktop.getDesktop().open(f);
        } catch (Exception e) {
            status = "Nie mogę otworzyć folderu: " + f;
        }
    }

    private void addMod() {
        JFileChooser ch = new JFileChooser();
        ch.setMultiSelectionEnabled(true);
        ch.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter("Mody (.jar)", "jar"));
        if (ch.showOpenDialog(this) != JFileChooser.APPROVE_OPTION) return;
        File dir = modsDir();
        dir.mkdirs();
        for (File f : ch.getSelectedFiles()) {
            try {
                Files.copy(f.toPath(), new File(dir, f.getName()).toPath(), StandardCopyOption.REPLACE_EXISTING);
            } catch (Exception e) {
                status = "Nie udało się skopiować " + f.getName();
            }
        }
    }

    private void chooseMinecraftDir() {
        JFileChooser ch = new JFileChooser(settings.minecraftDir());
        ch.setFileSelectionMode(JFileChooser.DIRECTORIES_ONLY);
        if (ch.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            settings.setMinecraftDir(ch.getSelectedFile());
            settings.save();
        }
    }

    // ---------- rysowanie ----------

    private class Root extends JPanel {
        private final List<Rectangle> hitRects = new ArrayList<Rectangle>();
        private final List<Runnable> hitActions = new ArrayList<Runnable>();
        private int mx = -1, my = -1;
        private Point dragFrom;
        private boolean draggingRam;
        private Rectangle ramTrack;

        Root() {
            MouseAdapter m = new MouseAdapter() {
                @Override
                public void mouseMoved(MouseEvent e) {
                    mx = e.getX();
                    my = e.getY();
                    boolean hand = false;
                    for (Rectangle r : hitRects) if (r.contains(mx, my)) hand = true;
                    setCursor(Cursor.getPredefinedCursor(hand ? Cursor.HAND_CURSOR : Cursor.DEFAULT_CURSOR));
                    repaint();
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    mx = my = -1;
                    repaint();
                }

                @Override
                public void mousePressed(MouseEvent e) {
                    if (ramTrack != null && ramTrack.contains(e.getPoint())) {
                        draggingRam = true;
                        setRamFrom(e.getX());
                        return;
                    }
                    for (int i = hitRects.size() - 1; i >= 0; i--) {
                        if (hitRects.get(i).contains(e.getPoint())) {
                            hitActions.get(i).run();
                            repaint();
                            return;
                        }
                    }
                    if (e.getY() < TITLE) dragFrom = e.getPoint();
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    if (draggingRam) {
                        setRamFrom(e.getX());
                    } else if (dragFrom != null) {
                        Point loc = getLocation();
                        LauncherFrame.this.setLocation(LauncherFrame.this.getX() + e.getX() - dragFrom.x,
                                LauncherFrame.this.getY() + e.getY() - dragFrom.y);
                    }
                }

                @Override
                public void mouseReleased(MouseEvent e) {
                    if (draggingRam) settings.save();
                    draggingRam = false;
                    dragFrom = null;
                }

                @Override
                public void mouseWheelMoved(MouseWheelEvent e) {
                    if (view == MODS) {
                        modsScroll = Math.max(0, modsScroll + e.getWheelRotation() * 30);
                        repaint();
                    }
                }
            };
            addMouseListener(m);
            addMouseMotionListener(m);
            addMouseWheelListener(m);
        }

        private void setRamFrom(int x) {
            double f = (x - ramTrack.x) / (double) ramTrack.width;
            settings.setRam((int) Math.round(1 + Math.max(0, Math.min(1, f)) * 15));
            repaint();
        }

        private boolean hover(int x, int y, int w, int h) {
            return mx >= x && mx < x + w && my >= y && my < y + h;
        }

        private void hit(int x, int y, int w, int h, Runnable action) {
            hitRects.add(new Rectangle(x, y, w, h));
            hitActions.add(action);
        }

        @Override
        protected void paintComponent(Graphics graphics) {
            Graphics2D g = (Graphics2D) graphics.create();
            Ui.hints(g);
            hitRects.clear();
            hitActions.clear();
            ramTrack = null;

            g.setColor(Ui.PANEL);
            g.fillRect(0, 0, W, H);
            drawSidebar(g);
            drawTitleBar(g);
            if (view == PLAY) drawPlay(g);
            else if (view == MODS) drawMods(g);
            else drawSettings(g);
            g.setColor(Ui.BORDER);
            g.drawRect(0, 0, W - 1, H - 1);
            g.dispose();
        }

        private void drawSidebar(Graphics2D g) {
            g.setColor(Ui.SIDEBAR);
            g.fillRect(0, 0, SIDE, H);
            g.setColor(Ui.BORDER);
            g.fillRect(SIDE, 0, 1, H);
            if (Ui.logo != null) g.drawImage(Ui.logo, 24, 28, 44, 44, null);
            g.setColor(Ui.TEXT);
            g.setFont(Ui.font(19f));
            Ui.spaced(g, "PVP HUD", 80, 52, 2.5f);
            g.setColor(Ui.ACCENT);
            g.setFont(Ui.font(10f));
            Ui.spaced(g, "LAUNCHER", 81, 68, 3f);

            String[] names = {"Graj", "Mody", "Ustawienia"};
            for (int i = 0; i < names.length; i++) {
                int y = 112 + i * 46;
                final int v = i;
                boolean on = view == i, h = hover(14, y, SIDE - 28, 38);
                if (on || h) Ui.rect(g, 14, y, SIDE - 28, 38, 6, on ? new Color(0x1F2633) : new Color(0x181B22));
                if (on) Ui.rect(g, 14, y + 8, 3, 22, 1, Ui.ACCENT);
                Color c = on ? Ui.TEXT : (h ? new Color(0xD0D4DC) : Ui.DIM);
                navIcon(g, i, 32, y + 11, c);
                g.setColor(c);
                g.setFont(Ui.font(14f));
                g.drawString(names[i], 62, y + 25);
                hit(14, y, SIDE - 28, 38, () -> view = v);
            }

            g.setFont(Ui.font(10.5f));
            g.setColor(Ui.FAINT);
            g.drawString("PvP HUD 2.0 • Minecraft", 24, H - 38);
            g.drawString(targets.isEmpty() ? "" : targets.get(0).mc + " – " + targets.get(targets.size() - 1).mc, 24, H - 22);
        }

        private void navIcon(Graphics2D g, int i, int x, int y, Color c) {
            g.setColor(c);
            if (i == PLAY) {
                g.fillPolygon(new Polygon(new int[]{x + 2, x + 15, x + 2}, new int[]{y, y + 8, y + 16}, 3));
            } else if (i == MODS) {
                for (int k = 0; k < 4; k++) Ui.rect(g, x + (k % 2) * 9, y + (k / 2) * 9, 7, 7, 2, c);
            } else {
                g.fillOval(x + 1, y + 1, 15, 15);
                g.setColor(Ui.SIDEBAR);
                g.fillOval(x + 5, y + 5, 7, 7);
                g.setColor(c);
                for (int k = 0; k < 8; k++) {
                    double a = Math.toRadians(k * 45);
                    int cx = (int) Math.round(x + 8.5 + Math.cos(a) * 8.5), cy = (int) Math.round(y + 8.5 + Math.sin(a) * 8.5);
                    g.fillRect(cx - 2, cy - 2, 4, 4);
                }
            }
        }

        private void drawTitleBar(Graphics2D g) {
            g.setFont(Ui.font(11f));
            g.setColor(Ui.FAINT);
            g.drawString(view == PLAY ? "GRAJ" : view == MODS ? "MODY" : "USTAWIENIA", SIDE + 24, 25);
            int cx = W - 44, mxx = W - 84;
            boolean hc = hover(cx, 6, 32, 28), hm = hover(mxx, 6, 32, 28);
            if (hc) Ui.rect(g, cx, 6, 32, 28, 5, Ui.OFF);
            if (hm) Ui.rect(g, mxx, 6, 32, 28, 5, Ui.CARD_HOVER);
            g.setColor(Ui.TEXT);
            g.setStroke(new java.awt.BasicStroke(1.6f));
            g.drawLine(cx + 11, 15, cx + 21, 25);
            g.drawLine(cx + 21, 15, cx + 11, 25);
            g.drawLine(mxx + 11, 20, mxx + 21, 20);
            hit(cx, 6, 32, 28, () -> System.exit(0));
            hit(mxx, 6, 32, 28, () -> setState(JFrame.ICONIFIED));
        }

        // ---------- GRAJ ----------

        private void drawPlay(Graphics2D g) {
            int x0 = SIDE + 24, cw = W - SIDE - 48;

            // baner
            int by = TITLE + 8, bh = 168;
            g.setPaint(new GradientPaint(x0, by, new Color(0x1E3A6E), x0 + cw, by + bh, new Color(0x161A23)));
            g.fill(new java.awt.geom.RoundRectangle2D.Float(x0, by, cw, bh, 16, 16));
            if (Ui.logo != null) {
                java.awt.Composite old = g.getComposite();
                g.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.18f));
                g.drawImage(Ui.logo, x0 + cw - 190, by + 4, 160, 160, null);
                g.setComposite(old);
            }
            g.setColor(Ui.TEXT);
            g.setFont(Ui.font(30f));
            g.drawString("PvP HUD 2.0", x0 + 28, by + 58);
            g.setFont(Ui.font(13f));
            g.setColor(new Color(0xC9D3E6));
            g.drawString("HUD w stylu klientów PvP, minimapa, waypointy, zoom, fullbright i więcej.", x0 + 28, by + 88);
            g.drawString("W grze: prawy Shift – edytor HUD, przycisk MODUŁY – menu.", x0 + 28, by + 110);
            g.setColor(Ui.alpha(Color.WHITE, 140));
            g.setFont(Ui.font(11f));
            g.drawString("Nie trzeba instalować Fabric API – potrzebne części są w modzie.", x0 + 28, by + 140);

            // wersje
            g.setFont(Ui.font(11f));
            g.setColor(Ui.DIM);
            Ui.spaced(g, "WERSJA GRY", x0, by + bh + 32, 2f);
            List<Installer.Target> list = sortedTargets();
            int cols = 6, chipW = (cw - (cols - 1) * 10) / cols, chipH = 34;
            for (int i = 0; i < list.size(); i++) {
                final Installer.Target t = list.get(i);
                int x = x0 + (i % cols) * (chipW + 10), y = by + bh + 44 + (i / cols) * (chipH + 10);
                boolean on = t == selected, h = hover(x, y, chipW, chipH);
                Ui.rect(g, x, y, chipW, chipH, 6, on ? Ui.ACCENT : (h ? Ui.CARD_HOVER : Ui.CARD));
                if (!on) Ui.border(g, x, y, chipW, chipH, 6, Ui.BORDER);
                g.setColor(on ? Ui.TEXT : new Color(0xD0D4DC));
                g.setFont(Ui.font(14f));
                Ui.centered(g, t.mc, x + chipW / 2, y + 23);
                hit(x, y, chipW, chipH, () -> {
                    if (!busy) {
                        selected = t;
                        settings.setLastVersion(t.mc);
                        settings.save();
                    }
                });
            }

            // status + pasek postępu
            int sy = H - 132, sw = cw - 270;
            Ui.rect(g, x0, sy, sw, 96, 10, Ui.CARD);
            g.setFont(Ui.font(11f));
            g.setColor(Ui.DIM);
            Ui.spaced(g, "STATUS", x0 + 18, sy + 26, 2f);
            g.setFont(Ui.font(12.5f));
            g.setColor(failed ? new Color(0xFF7A7A) : Ui.TEXT);
            drawWrapped(g, status, x0 + 18, sy + 48, sw - 36, 2);
            Ui.rect(g, x0 + 18, sy + 78, sw - 36, 6, 3, new Color(0x2A2E38));
            if (progress > 0) Ui.rect(g, x0 + 18, sy + 78, (int) Math.max(6, (sw - 36) * progress), 6, 3, failed ? Ui.OFF : Ui.ACCENT);

            // GRAJ
            int px = x0 + cw - 254, pw = 254;
            boolean hp = hover(px, sy, pw, 96) && !busy;
            Ui.rect(g, px, sy, pw, 96, 10, busy ? new Color(0x3A4458) : (hp ? Ui.ACCENT_HOVER : Ui.ACCENT));
            g.setColor(Ui.TEXT);
            g.setFont(Ui.font(28f));
            String label = busy ? "INSTALUJĘ…" : "GRAJ";
            int lw = Ui.spacedWidth(g, label, 4f);
            Ui.spaced(g, label, px + pw / 2 - lw / 2, sy + 52, 4f);
            g.setFont(Ui.font(11.5f));
            g.setColor(Ui.alpha(Color.WHITE, 200));
            Ui.centered(g, selected == null ? "" : "Minecraft " + selected.mc + " • Fabric", px + pw / 2, sy + 76);
            hit(px, sy, pw, 96, LauncherFrame.this::play);

            g.setFont(Ui.font(10.5f));
            g.setColor(Ui.FAINT);
            g.drawString("Logowanie kontem Microsoft odbywa się w oficjalnym Minecraft Launcherze.", x0, H - 16);
        }

        private void drawWrapped(Graphics2D g, String text, int x, int y, int width, int maxLines) {
            java.awt.FontMetrics fm = g.getFontMetrics();
            List<String> lines = new ArrayList<String>();
            StringBuilder line = new StringBuilder();
            for (String word : text.split(" ")) {
                String next = line.length() == 0 ? word : line + " " + word;
                if (fm.stringWidth(next) > width && line.length() > 0) {
                    lines.add(line.toString());
                    line = new StringBuilder(word);
                } else {
                    line = new StringBuilder(next);
                }
            }
            if (line.length() > 0) lines.add(line.toString());
            for (int i = 0; i < Math.min(maxLines, lines.size()); i++) g.drawString(lines.get(i), x, y + i * 17 - (lines.size() > 1 ? 8 : 0));
        }

        // ---------- MODY ----------

        private void drawMods(Graphics2D g) {
            int x0 = SIDE + 24, cw = W - SIDE - 48;
            g.setColor(Ui.TEXT);
            g.setFont(Ui.font(22f));
            g.drawString("Mody – Minecraft " + (selected == null ? "" : selected.mc), x0, TITLE + 32);
            File dir = modsDir();
            g.setFont(Ui.font(11f));
            g.setColor(Ui.DIM);
            g.drawString(dir == null ? "" : dir.getAbsolutePath(), x0, TITLE + 54);

            int bx = x0 + cw - 290;
            button(g, bx, TITLE + 14, 140, 34, "Otwórz folder", false, () -> openFolder(modsDir()));
            button(g, bx + 150, TITLE + 14, 140, 34, "Dodaj mod…", true, LauncherFrame.this::addMod);

            int ly = TITLE + 76, lh = H - ly - 24;
            Ui.rect(g, x0, ly, cw, lh, 10, Ui.CARD);
            File[] files = dir == null ? null : dir.listFiles((d, n) -> n.toLowerCase().endsWith(".jar"));
            if (files == null || files.length == 0) {
                g.setColor(Ui.DIM);
                g.setFont(Ui.font(13f));
                Ui.centered(g, files == null ? "Ta wersja nie jest jeszcze zainstalowana – kliknij GRAJ w zakładce Graj."
                        : "Brak modów w folderze.", x0 + cw / 2, ly + lh / 2);
                return;
            }
            Arrays.sort(files);
            java.awt.Shape clip = g.getClip();
            g.clipRect(x0, ly + 6, cw, lh - 12);
            int rowH = 44;
            modsScroll = Math.min(modsScroll, Math.max(0, files.length * rowH - lh + 12));
            for (int i = 0; i < files.length; i++) {
                final File f = files[i];
                int y = ly + 8 + i * rowH - modsScroll;
                if (y + rowH < ly || y > ly + lh) continue;
                boolean h = hover(x0 + 8, y, cw - 16, rowH - 4);
                Ui.rect(g, x0 + 8, y, cw - 16, rowH - 4, 6, h ? Ui.CARD_HOVER : new Color(0x20232B));
                boolean ours = f.getName().startsWith("pvphud-");
                Ui.rect(g, x0 + 20, y + 12, 16, 16, 4, ours ? Ui.ACCENT : new Color(0x3A3F4B));
                g.setColor(Ui.TEXT);
                g.setFont(Ui.font(13f));
                g.drawString(f.getName(), x0 + 48, y + 18);
                g.setColor(Ui.DIM);
                g.setFont(Ui.font(10.5f));
                g.drawString(String.format("%.1f MB", f.length() / 1048576.0) + (ours ? "  •  PvP HUD" : ""), x0 + 48, y + 33);
                int dx = x0 + cw - 50;
                boolean hd = hover(dx, y + 8, 26, 24);
                Ui.rect(g, dx, y + 8, 26, 24, 5, hd ? Ui.OFF : new Color(0x2A2E37));
                g.setColor(Ui.TEXT);
                g.drawLine(dx + 9, y + 15, dx + 17, y + 25);
                g.drawLine(dx + 17, y + 15, dx + 9, y + 25);
                hit(dx, y + 8, 26, 24, () -> f.delete());
            }
            g.setClip(clip);
        }

        // ---------- USTAWIENIA ----------

        private void drawSettings(Graphics2D g) {
            int x0 = SIDE + 24, cw = W - SIDE - 48;
            g.setColor(Ui.TEXT);
            g.setFont(Ui.font(22f));
            g.drawString("Ustawienia", x0, TITLE + 32);

            int y = TITLE + 56;
            // folder Minecrafta
            Ui.rect(g, x0, y, cw, 76, 10, Ui.CARD);
            g.setFont(Ui.font(14f));
            g.setColor(Ui.TEXT);
            g.drawString("Folder Minecrafta", x0 + 20, y + 30);
            g.setFont(Ui.font(11f));
            g.setColor(Ui.DIM);
            g.drawString(settings.minecraftDir().getAbsolutePath(), x0 + 20, y + 52);
            button(g, x0 + cw - 250, y + 21, 110, 34, "Domyślny", false, () -> {
                settings.setMinecraftDir(Installer.defaultMinecraftDir());
                settings.save();
            });
            button(g, x0 + cw - 130, y + 21, 110, 34, "Zmień…", true, LauncherFrame.this::chooseMinecraftDir);

            // RAM
            y += 88;
            Ui.rect(g, x0, y, cw, 76, 10, Ui.CARD);
            g.setFont(Ui.font(14f));
            g.setColor(Ui.TEXT);
            g.drawString("Pamięć RAM dla gry", x0 + 20, y + 30);
            g.setFont(Ui.font(11f));
            g.setColor(Ui.DIM);
            g.drawString("Zalecane 4 GB. Za dużo potrafi zwolnić grę.", x0 + 20, y + 52);
            int tx = x0 + cw - 330, tw = 240;
            ramTrack = new Rectangle(tx - 6, y + 26, tw + 12, 24);
            float f = (settings.ram() - 1) / 15f;
            Ui.rect(g, tx, y + 36, tw, 6, 3, new Color(0x2E333F));
            Ui.rect(g, tx, y + 36, Math.max(6, (int) (tw * f)), 6, 3, Ui.ACCENT);
            Ui.rect(g, tx + (int) ((tw - 14) * f), y + 30, 14, 18, 7, Color.WHITE);
            g.setColor(Ui.TEXT);
            g.setFont(Ui.font(15f));
            g.drawString(settings.ram() + " GB", tx + tw + 22, y + 45);

            // przełączniki
            y += 88;
            y = toggleRow(g, x0, y, cw, "Otwórz Minecraft Launcher po instalacji",
                    "Po kliknięciu GRAJ launcher sam otworzy oficjalny Minecraft Launcher.",
                    settings.openLauncher(), () -> {
                        settings.setOpenLauncher(!settings.openLauncher());
                        settings.save();
                    });
            toggleRow(g, x0, y, cw, "Instaluj też pełne Fabric API",
                    "Potrzebne tylko, jeśli dodasz inne mody, które go wymagają.",
                    settings.fullFabricApi(), () -> {
                        settings.setFullFabricApi(!settings.fullFabricApi());
                        settings.save();
                    });
        }

        private int toggleRow(Graphics2D g, int x0, int y, int cw, String title, String desc, boolean on, Runnable action) {
            boolean h = hover(x0, y, cw, 76);
            Ui.rect(g, x0, y, cw, 76, 10, h ? Ui.CARD_HOVER : Ui.CARD);
            g.setFont(Ui.font(14f));
            g.setColor(Ui.TEXT);
            g.drawString(title, x0 + 20, y + 30);
            g.setFont(Ui.font(11f));
            g.setColor(Ui.DIM);
            g.drawString(desc, x0 + 20, y + 52);
            int sx = x0 + cw - 70;
            Ui.rect(g, sx, y + 26, 46, 24, 12, on ? Ui.ON : new Color(0x3A3F4B));
            Ui.rect(g, on ? sx + 24 : sx + 3, y + 29, 18, 18, 9, Color.WHITE);
            hit(x0, y, cw, 76, action);
            return y + 88;
        }

        private void button(Graphics2D g, int x, int y, int w, int h, String label, boolean primary, Runnable action) {
            boolean hv = hover(x, y, w, h);
            Ui.rect(g, x, y, w, h, 7, primary ? (hv ? Ui.ACCENT_HOVER : Ui.ACCENT) : (hv ? Ui.CARD_HOVER : new Color(0x262A35)));
            g.setColor(Ui.TEXT);
            g.setFont(Ui.font(12.5f));
            Ui.centered(g, label, x + w / 2, y + h / 2 + 5);
            hit(x, y, w, h, action);
        }
    }
}
