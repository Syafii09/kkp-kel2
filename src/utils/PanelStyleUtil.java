package utils;

import java.awt.Color;
import javax.swing.JPanel;

/**
 * Utilitas untuk mengubah JPanel biasa (hasil NetBeans GUI Builder) menjadi panel
 * dengan sudut melengkung (Rounded Corner Card) bergaya aplikasi modern tanpa merombak form.
 *
 * Tetap menghormati properti `isOpaque()`: jika panel diatur transparan (opaque = false)
 * di GUI Builder, utilitas ini tidak akan memaksanya menjadi berwarna putih solid.
 */
public class PanelStyleUtil {

    public static final Color DEFAULT_CARD_BG = Color.WHITE;
    public static final Color DEFAULT_BORDER_COLOR = new Color(226, 232, 240); // #E2EEF9
    public static final int DEFAULT_ARC = 20;

    /**
     * Mengubah JPanel menjadi card modern:
     * - Jika panel opaque (nyala): berikan sudut melengkung, latar putih, dan border tipis.
     * - Jika panel non-opaque (mati / transparan): pertahankan transparansinya (jangan timpa dengan warna putih).
     */
    public static void makeCard(JPanel panel) {
        makeCard(panel, DEFAULT_ARC);
    }

    /**
     * Mengubah JPanel menjadi card modern dengan radius sudut tertentu.
     */
    public static void makeCard(JPanel panel, int arc) {
        if (panel == null) {
            return;
        }

        // Jika panel sengaja diatur transparan (opaque = false) di NetBeans GUI Builder,
        // pertahankan status transparansinya dan jangan paksa background solid.
        if (!panel.isOpaque()) {
            panel.putClientProperty("FlatLaf.style", "arc: " + arc);
            return;
        }

        panel.setBackground(DEFAULT_CARD_BG);
        String hexBorder = toHex(DEFAULT_BORDER_COLOR);
        String hexBg = toHex(DEFAULT_CARD_BG);

        panel.putClientProperty("FlatLaf.style",
                "arc: " + arc
                + "; background: #" + hexBg
                + "; border: 10,14,10,14,#" + hexBorder + ",1," + arc);
        panel.revalidate();
        panel.repaint();
    }

    /**
     * Mengubah JPanel menjadi rounded corner dengan warna latar dan border kustom.
     */
    public static void makeRounded(JPanel panel, int arc, Color bgColor, Color borderColor) {
        if (panel == null) {
            return;
        }

        if (!panel.isOpaque()) {
            panel.putClientProperty("FlatLaf.style", "arc: " + arc);
            return;
        }

        Color bg = bgColor != null ? bgColor : panel.getBackground();
        Color border = borderColor != null ? borderColor : DEFAULT_BORDER_COLOR;
        panel.setBackground(bg);

        String hexBorder = toHex(border);
        String hexBg = toHex(bg);

        panel.putClientProperty("FlatLaf.style",
                "arc: " + arc
                + "; background: #" + hexBg
                + "; border: 1,1,1,1,#" + hexBorder + ",1," + arc);
        panel.revalidate();
        panel.repaint();
    }

    /**
     * Mengubah JPanel menjadi rounded corner sederhana berdasarkan warna background saat ini.
     */
    public static void makeRounded(JPanel panel, int arc) {
        if (panel == null) {
            return;
        }

        if (!panel.isOpaque()) {
            panel.putClientProperty("FlatLaf.style", "arc: " + arc);
            return;
        }

        String hexBorder = toHex(DEFAULT_BORDER_COLOR);
        panel.putClientProperty("FlatLaf.style",
                "arc: " + arc
                + "; border: 1,1,1,1,#" + hexBorder + ",1," + arc);
        panel.revalidate();
        panel.repaint();
    }

    private static String toHex(Color c) {
        return String.format("%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }
}
