package pl.pvphud.launcher;

import javax.imageio.ImageIO;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;
import java.io.InputStream;

/** Kolory, czcionki i rysowanie w stylu menu moda. */
public final class Ui {
    public static final Color BG = new Color(0x0D0F13);
    public static final Color PANEL = new Color(0x111318);
    public static final Color SIDEBAR = new Color(0x0F1115);
    public static final Color CARD = new Color(0x1B1E26);
    public static final Color CARD_HOVER = new Color(0x252935);
    public static final Color BORDER = new Color(0x2A2E38);
    public static final Color ACCENT = new Color(0x5599FF);
    public static final Color ACCENT_HOVER = new Color(0x77B0FF);
    public static final Color TEXT = Color.WHITE;
    public static final Color DIM = new Color(0x9BA1AD);
    public static final Color FAINT = new Color(0x5F6571);
    public static final Color ON = new Color(0x2BB673);
    public static final Color OFF = new Color(0xD9434A);

    private static Font base;
    public static Image logo;

    private Ui() {
    }

    static void load() {
        try (InputStream in = Ui.class.getResourceAsStream("/poppins.ttf")) {
            base = Font.createFont(Font.TRUETYPE_FONT, in);
        } catch (Exception e) {
            base = new Font(Font.SANS_SERIF, Font.BOLD, 12);
        }
        try (InputStream in = Ui.class.getResourceAsStream("/logo.png")) {
            logo = ImageIO.read(in);
        } catch (Exception ignored) {
            logo = null;
        }
    }

    public static Font font(float size) {
        return base.deriveFont(size);
    }

    public static void hints(Graphics2D g) {
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
    }

    public static void rect(Graphics2D g, int x, int y, int w, int h, int r, Color c) {
        g.setColor(c);
        g.fill(new RoundRectangle2D.Float(x, y, w, h, r * 2, r * 2));
    }

    public static void border(Graphics2D g, int x, int y, int w, int h, int r, Color c) {
        g.setColor(c);
        g.setStroke(new BasicStroke(1f));
        g.draw(new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, w - 1, h - 1, r * 2, r * 2));
    }

    /** Tekst z odstępami między literami (nagłówki). */
    public static void spaced(Graphics2D g, String s, int x, int y, float spacing) {
        FontMetrics fm = g.getFontMetrics();
        float cx = x;
        for (int i = 0; i < s.length(); i++) {
            String ch = String.valueOf(s.charAt(i));
            g.drawString(ch, cx, y);
            cx += fm.stringWidth(ch) + spacing;
        }
    }

    public static int spacedWidth(Graphics2D g, String s, float spacing) {
        FontMetrics fm = g.getFontMetrics();
        return (int) (fm.stringWidth(s) + spacing * Math.max(0, s.length() - 1));
    }

    public static void centered(Graphics2D g, String s, int cx, int baseline) {
        g.drawString(s, cx - g.getFontMetrics().stringWidth(s) / 2, baseline);
    }

    public static Color alpha(Color c, int a) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), a);
    }
}
