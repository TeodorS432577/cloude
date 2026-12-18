package pl.pvphud.launcher;

import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Desktop;
import java.awt.Dimension;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.RadialGradientPaint;
import java.awt.Rectangle;
import java.awt.Shape;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.Point2D;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/** Okno launchera NonClient: karta z logo, wyborem wersji, przyciskiem GRAJ, ustawieniami i folderem gry. */
public class LauncherFrame extends JFrame {
    private static final int W = 1000, H = 620;
    private static final int CARD_W = 440, CARD_H = 486;
    private static final Color PURPLE = new Color(0x8B5CF6), CYAN = new Color(0x22D3EE);
    private static final Color CARD = new Color(0x121826), CARD_BORDER = new Color(0x232A3A);
    private static final Color FIELD = new Color(0x0C111C), FIELD_BORDER = new Color(0x2A3245);

    private final Settings settings = new Settings();
    private final List<Installer.Target> targets;
    private Installer.Target selected;
    private boolean showSettings;
    private boolean dropdownOpen;
    private int dropdownScroll;

    private volatile String status = "Gotowy do gry";
    private volatile double progress = 0;
    private volatile boolean busy;
    private volatile boolean failed;

    private final int[][] stars = new int[90][3];

    public LauncherFrame(List<Installer.Target> targets) {
        super("NonClient");
        this.targets = targets;
        for (Installer.Target t : targets) if (t.mc.equals(settings.lastVersion())) selected = t;
        if (selected == null && !targets.isEmpty()) selected = targets.get(targets.size() - 1);
        Random r = new Random(7);
        for (int[] s : stars) {
            s[0] = r.nextInt(W);
            s[1] = r.nextInt(H);
            s[2] = 1 + r.nextInt(3);
        }
        setUndecorated(true);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        if (Ui.logo != null) setIconImage(Ui.logo);
        Root root = new Root();
        root.setPreferredSize(new Dimension(W, H));
        setContentPane(root);
        pack();
        setLocationRelativeTo(null);
    }

    private List<Installer.Target> sortedTargets() {
        List<Installer.Target> l = new ArrayList<Installer.Target>(targets);
        java.util.Collections.reverse(l);
        return l;
    }

    // ---------- akcje ----------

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
                            : "Nie znalazłem Minecraft Launchera. Otwórz go i wybierz profil „" + profile + "”.";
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
        }, "nonclient-install").start();
    }

    private void repaintLater() {
        SwingUtilities.invokeLater(this::repaint);
    }

    private void openGameFolder() {
        if (selected == null) return;
        File dir = Installer.gameDir(settings.minecraftDir(), selected.mc);
        try {
            if (!dir.isDirectory()) dir.mkdirs();
            Desktop.getDesktop().open(dir);
        } catch (Exception e) {
            status = "Nie mogę otworzyć folderu: " + dir;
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
        private Rectangle ramTrack, dropdownRect;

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
                    if (dropdownOpen) {
                        dropdownOpen = false;
                        repaint();
                        return;
                    }
                    if (e.getY() < 50) dragFrom = e.getPoint();
                }

                @Override
                public void mouseDragged(MouseEvent e) {
                    if (draggingRam) {
                        setRamFrom(e.getX());
                    } else if (dragFrom != null) {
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
                    if (dropdownOpen) {
                        int max = Math.max(0, targets.size() - 6) * 36;
                        dropdownScroll = Math.max(0, Math.min(max, dropdownScroll + e.getWheelRotation() * 36));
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
            dropdownRect = null;

            drawBackground(g);
            drawTopBar(g);
            int cx = (W - CARD_W) / 2, cy = 78;
            Ui.rect(g, cx, cy, CARD_W, CARD_H, 22, CARD);
            Ui.border(g, cx, cy, CARD_W, CARD_H, 22, CARD_BORDER);
            if (showSettings) drawSettings(g, cx, cy);
            else drawMain(g, cx, cy);

            g.setFont(Ui.font(11f));
            g.setColor(new Color(0x8A93A6));
            g.drawString(selected == null ? "" : "Minecraft " + selected.mc + "  •  Fabric", 26, H - 22);
            String ver = "NonClient v2.0";
            g.drawString(ver, W - 26 - g.getFontMetrics().stringWidth(ver), H - 22);

            if (dropdownOpen && !showSettings) drawDropdown(g);
            g.setColor(new Color(0x1E2433));
            g.drawRect(0, 0, W - 1, H - 1);
            g.dispose();
        }

        private void drawBackground(Graphics2D g) {
            g.setPaint(new GradientPaint(0, 0, new Color(0x0B0E17), 0, H, new Color(0x0D1020)));
            g.fillRect(0, 0, W, H);
            g.setPaint(new RadialGradientPaint(new Point2D.Float(W / 2f, 150), 430,
                    new float[]{0f, 1f}, new Color[]{new Color(139, 92, 246, 45), new Color(139, 92, 246, 0)}));
            g.fillRect(0, 0, W, H);
            for (int[] s : stars) {
                g.setColor(new Color(255, 255, 255, 40 + s[2] * 35));
                g.fillOval(s[0], s[1], s[2] + 1, s[2] + 1);
            }
        }

        private void drawTopBar(Graphics2D g) {
            if (Ui.logo != null) g.drawImage(Ui.logo, 24, 14, 26, 26, null);
            g.setColor(Ui.TEXT);
            g.setFont(Ui.font(16f));
            g.drawString("NonClient", 60, 33);
            g.setFont(Ui.font(11f));
            g.setColor(new Color(0x6B7488));
            g.drawString("v2.0", 60 + g.getFontMetrics(Ui.font(16f)).stringWidth("NonClient") + 8, 33);
            int cx = W - 44, mxx = W - 84;
            boolean hc = hover(cx, 12, 32, 28), hm = hover(mxx, 12, 32, 28);
            if (hc) Ui.rect(g, cx, 12, 32, 28, 6, Ui.OFF);
            if (hm) Ui.rect(g, mxx, 12, 32, 28, 6, new Color(0x232A3A));
            g.setColor(new Color(0xC9CED8));
            g.setStroke(new BasicStroke(1.4f));
            g.drawLine(cx + 12, 21, cx + 20, 29);
            g.drawLine(cx + 20, 21, cx + 12, 29);
            g.drawLine(mxx + 11, 26, mxx + 21, 26);
            hit(cx, 12, 32, 28, () -> System.exit(0));
            hit(mxx, 12, 32, 28, () -> setState(JFrame.ICONIFIED));
        }

        private void drawMain(Graphics2D g, int cx, int cy) {
            int mid = cx + CARD_W / 2;
            if (Ui.logo != null) g.drawImage(Ui.logo, mid - 38, cy + 26, 76, 76, null);
            g.setColor(Ui.TEXT);
            g.setFont(Ui.font(34f));
            Ui.centered(g, "NonClient", mid, cy + 146);
            g.setFont(Ui.font(10.5f));
            g.setColor(new Color(0x8A93A6));
            String sub = "KLIENT PVP  •  FABRIC";
            Ui.spaced(g, sub, mid - Ui.spacedWidth(g, sub, 1f) / 2, cy + 170, 1f);

            int fx = cx + 40, fw = CARD_W - 80;
            g.setFont(Ui.font(11f));
            g.setColor(new Color(0x9BA4B8));
            Ui.spaced(g, "WERSJA GRY", fx + 2, cy + 214, 1f);

            // wybór wersji (lista rozwijana)
            int dy = cy + 226;
            boolean hd = hover(fx, dy, fw, 46);
            Ui.rect(g, fx, dy, fw, 46, 10, FIELD);
            Ui.border(g, fx, dy, fw, 46, 10, dropdownOpen || hd ? PURPLE : FIELD_BORDER);
            g.setColor(Ui.TEXT);
            g.setFont(Ui.font(14f));
            g.drawString(selected == null ? "-" : "Minecraft " + selected.mc, fx + 16, dy + 29);
            g.setColor(new Color(0x9BA4B8));
            g.setStroke(new BasicStroke(1.8f));
            int ax = fx + fw - 26, ay = dy + 20;
            if (dropdownOpen) {
                g.drawLine(ax, ay + 6, ax + 6, ay);
                g.drawLine(ax + 6, ay, ax + 12, ay + 6);
            } else {
                g.drawLine(ax, ay, ax + 6, ay + 6);
                g.drawLine(ax + 6, ay + 6, ax + 12, ay);
            }
            dropdownRect = new Rectangle(fx, dy, fw, 46);
            hit(fx, dy, fw, 46, () -> {
                if (!busy) dropdownOpen = !dropdownOpen;
            });

            // GRAJ
            int by = dy + 64;
            boolean hp = hover(fx, by, fw, 48) && !busy;
            Shape btn = new RoundRectangle2D.Float(fx, by, fw, 48, 20, 20);
            Color a = busy ? new Color(0x4B3E8A) : PURPLE, b = busy ? new Color(0x1E6E80) : CYAN;
            if (hp) {
                a = a.brighter();
                b = b.brighter();
            }
            g.setPaint(new GradientPaint(fx, by, a, fx + fw, by + 48, b));
            g.fill(btn);
            if (busy && progress > 0) {
                g.setColor(new Color(255, 255, 255, 40));
                g.fill(new RoundRectangle2D.Float(fx, by, (float) (fw * progress), 48, 20, 20));
            }
            g.setColor(Ui.TEXT);
            g.setFont(Ui.font(16f));
            String label = busy ? "INSTALUJĘ… " + Math.round(progress * 100) + "%" : "GRAJ";
            Ui.spaced(g, label, fx + fw / 2 - Ui.spacedWidth(g, label, 1.5f) / 2, by + 30, 1.5f);
            hit(fx, by, fw, 48, LauncherFrame.this::play);

            // USTAWIENIA / FOLDER GRY
            int sy = by + 64, hw = (fw - 12) / 2;
            smallButton(g, fx, sy, hw, 36, "USTAWIENIA", () -> {
                showSettings = true;
                dropdownOpen = false;
            });
            smallButton(g, fx + hw + 12, sy, hw, 36, "FOLDER GRY", LauncherFrame.this::openGameFolder);

            // status
            g.setFont(Ui.font(12f));
            g.setColor(failed ? new Color(0xFF7A7A) : new Color(0x8A93A6));
            drawCenteredWrapped(g, status, mid, sy + 66, fw);
            g.setFont(Ui.font(10f));
            g.setColor(new Color(0x5B6478));
            Ui.centered(g, "Logowanie kontem Microsoft w oficjalnym Minecraft Launcherze", mid, cy + CARD_H - 18);
        }

        private void drawDropdown(Graphics2D g) {
            if (dropdownRect == null) return;
            List<Installer.Target> list = sortedTargets();
            int rowH = 36, visible = Math.min(6, list.size());
            int x = dropdownRect.x, y = dropdownRect.y + dropdownRect.height + 6, w = dropdownRect.width, h = visible * rowH + 8;
            Ui.rect(g, x, y, w, h, 10, new Color(0x161D2C));
            Ui.border(g, x, y, w, h, 10, PURPLE);
            // osłona: klik w listę nie przechodzi do przycisków pod nią (wiersze mają wyższy priorytet)
            hit(x, y, w, h, () -> {
            });
            Shape clip = g.getClip();
            g.clipRect(x, y + 4, w, h - 8);
            for (int i = 0; i < list.size(); i++) {
                final Installer.Target t = list.get(i);
                int ry = y + 4 + i * rowH - dropdownScroll;
                if (ry + rowH < y || ry > y + h) continue;
                boolean on = t == selected, hv = hover(x + 4, ry, w - 8, rowH) && my >= y + 4 && my < y + h - 4;
                if (on || hv) Ui.rect(g, x + 4, ry, w - 8, rowH - 2, 7, on ? new Color(0x2B2350) : new Color(0x1F2738));
                g.setColor(on ? Ui.TEXT : new Color(0xC9CED8));
                g.setFont(Ui.font(13.5f));
                g.drawString("Minecraft " + t.mc, x + 16, ry + 23);
                if (on) {
                    g.setColor(PURPLE);
                    g.fillOval(x + w - 28, ry + 13, 8, 8);
                }
                if (ry >= y && ry + rowH <= y + h) {
                    hit(x + 4, ry, w - 8, rowH, () -> {
                        selected = t;
                        settings.setLastVersion(t.mc);
                        settings.save();
                        dropdownOpen = false;
                        status = "Gotowy do gry";
                        failed = false;
                    });
                }
            }
            g.setClip(clip);
            // pasek przewijania
            if (list.size() > visible) {
                int total = list.size() * rowH, track = h - 16;
                int bh = Math.max(20, track * visible * rowH / total);
                int byy = y + 8 + (int) ((track - bh) * (dropdownScroll / (double) ((list.size() - visible) * rowH)));
                Ui.rect(g, x + w - 8, byy, 3, bh, 1, new Color(0x4B5568));
            }
        }

        private void drawSettings(Graphics2D g, int cx, int cy) {
            int fx = cx + 36, fw = CARD_W - 72;
            g.setColor(Ui.TEXT);
            g.setFont(Ui.font(22f));
            g.drawString("Ustawienia", fx, cy + 54);

            int y = cy + 78;
            label(g, "FOLDER MINECRAFTA", fx, y);
            g.setFont(Ui.font(11.5f));
            g.setColor(new Color(0xC9CED8));
            String path = settings.minecraftDir().getAbsolutePath();
            while (g.getFontMetrics().stringWidth(path) > fw && path.length() > 4) path = "…" + path.substring(2);
            g.drawString(path, fx, y + 24);
            int hw = (fw - 10) / 2;
            smallButton(g, fx, y + 36, hw, 32, "ZMIEŃ…", LauncherFrame.this::chooseMinecraftDir);
            smallButton(g, fx + hw + 10, y + 36, hw, 32, "DOMYŚLNY", () -> {
                settings.setMinecraftDir(Installer.defaultMinecraftDir());
                settings.save();
            });

            y += 96;
            label(g, "PAMIĘĆ RAM DLA GRY", fx, y);
            int tw = fw - 70;
            ramTrack = new Rectangle(fx - 6, y + 14, tw + 12, 24);
            float f = (settings.ram() - 1) / 15f;
            Ui.rect(g, fx, y + 24, tw, 6, 3, new Color(0x2A3245));
            g.setPaint(new GradientPaint(fx, 0, PURPLE, fx + tw, 0, CYAN));
            g.fill(new RoundRectangle2D.Float(fx, y + 24, Math.max(6, tw * f), 6, 6, 6));
            Ui.rect(g, fx + (int) ((tw - 16) * f), y + 18, 16, 18, 8, Color.WHITE);
            g.setColor(Ui.TEXT);
            g.setFont(Ui.font(14f));
            g.drawString(settings.ram() + " GB", fx + tw + 16, y + 33);

            y += 58;
            y = toggle(g, fx, y, fw, "Otwórz Minecraft Launcher po instalacji", settings.openLauncher(), () -> {
                settings.setOpenLauncher(!settings.openLauncher());
                settings.save();
            });
            y = toggle(g, fx, y, fw, "Pełne Fabric API (dla innych modów)", settings.fullFabricApi(), () -> {
                settings.setFullFabricApi(!settings.fullFabricApi());
                settings.save();
            });

            int by = cy + CARD_H - 70;
            boolean hb = hover(fx, by, fw, 44);
            g.setPaint(new GradientPaint(fx, by, hb ? PURPLE.brighter() : PURPLE, fx + fw, by + 44, hb ? CYAN.brighter() : CYAN));
            g.fill(new RoundRectangle2D.Float(fx, by, fw, 44, 20, 20));
            g.setColor(Ui.TEXT);
            g.setFont(Ui.font(14f));
            Ui.spaced(g, "GOTOWE", fx + fw / 2 - Ui.spacedWidth(g, "GOTOWE", 1.5f) / 2, by + 28, 1.5f);
            hit(fx, by, fw, 44, () -> showSettings = false);
        }

        private void label(Graphics2D g, String s, int x, int y) {
            g.setFont(Ui.font(10.5f));
            g.setColor(new Color(0x9BA4B8));
            Ui.spaced(g, s, x, y, 1f);
        }

        private int toggle(Graphics2D g, int x, int y, int w, String text, boolean on, Runnable action) {
            boolean h = hover(x, y, w, 40);
            Ui.rect(g, x, y, w, 40, 9, h ? new Color(0x182033) : FIELD);
            Ui.border(g, x, y, w, 40, 9, FIELD_BORDER);
            g.setColor(new Color(0xD7DBE4));
            g.setFont(Ui.font(12.5f));
            g.drawString(text, x + 14, y + 25);
            int sx = x + w - 54;
            if (on) {
                g.setPaint(new GradientPaint(sx, 0, PURPLE, sx + 40, 0, CYAN));
                g.fill(new RoundRectangle2D.Float(sx, y + 10, 40, 20, 20, 20));
            } else {
                Ui.rect(g, sx, y + 10, 40, 20, 10, new Color(0x3A4256));
            }
            Ui.rect(g, on ? sx + 22 : sx + 2, y + 12, 16, 16, 8, Color.WHITE);
            hit(x, y, w, 40, action);
            return y + 50;
        }

        private void smallButton(Graphics2D g, int x, int y, int w, int h, String text, Runnable action) {
            boolean hv = hover(x, y, w, h);
            Ui.rect(g, x, y, w, h, 9, hv ? new Color(0x1B2233) : FIELD);
            Ui.border(g, x, y, w, h, 9, hv ? new Color(0x3B4560) : FIELD_BORDER);
            g.setColor(Ui.TEXT);
            g.setFont(Ui.font(11.5f));
            Ui.spaced(g, text, x + w / 2 - Ui.spacedWidth(g, text, 0.8f) / 2, y + h / 2 + 4, 0.8f);
            hit(x, y, w, h, action);
        }

        private void drawCenteredWrapped(Graphics2D g, String text, int cx, int y, int width) {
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
            for (int i = 0; i < Math.min(3, lines.size()); i++) Ui.centered(g, lines.get(i), cx, y + i * 17);
        }
    }
}
