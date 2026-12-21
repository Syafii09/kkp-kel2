package utils;

import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import javax.swing.JPanel;

/**
 * Komponen JPanel kustom dengan sudut membulat (Rounded Corner) bergaya modern.
 * Dapat digunakan langsung di kode atau diintegrasikan ke NetBeans Palette / Customize Code.
 */
public class RoundedPanel extends JPanel {

    private int cornerRadius = 20;
    private Color fillColor = Color.WHITE;
    private Color borderColor = new Color(226, 232, 240); // #E2E8F0
    private int borderWidth = 1;

    public RoundedPanel() {
        this(20, Color.WHITE);
    }

    public RoundedPanel(int radius) {
        this(radius, Color.WHITE);
    }

    public RoundedPanel(int radius, Color bgColor) {
        super();
        this.cornerRadius = radius;
        this.fillColor = bgColor != null ? bgColor : Color.WHITE;
        setOpaque(false);
        setBackground(fillColor);
        // Terapkan juga style FlatLaf jika library FlatLaf aktif
        putClientProperty("FlatLaf.style", "arc: " + radius);
    }

    public RoundedPanel(int radius, Color bgColor, Color borderColor, int borderWidth) {
        this(radius, bgColor);
        this.borderColor = borderColor;
        this.borderWidth = borderWidth;
    }

    public int getCornerRadius() {
        return cornerRadius;
    }

    public void setCornerRadius(int cornerRadius) {
        this.cornerRadius = cornerRadius;
        putClientProperty("FlatLaf.style", "arc: " + cornerRadius);
        repaint();
    }

    public Color getFillColor() {
        return fillColor;
    }

    public void setFillColor(Color fillColor) {
        this.fillColor = fillColor;
        setBackground(fillColor);
        repaint();
    }

    public Color getBorderColor() {
        return borderColor;
    }

    public void setBorderColor(Color borderColor) {
        this.borderColor = borderColor;
        repaint();
    }

    public int getBorderWidth() {
        return borderWidth;
    }

    public void setBorderWidth(int borderWidth) {
        this.borderWidth = borderWidth;
        repaint();
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int width = getWidth();
        int height = getHeight();

        // Gambar latar belakang melengkung
        Color bg = fillColor != null ? fillColor : getBackground();
        g2.setColor(bg);
        g2.fillRoundRect(0, 0, width, height, cornerRadius, cornerRadius);

        // Gambar border jika ada
        if (borderColor != null && borderWidth > 0) {
            g2.setColor(borderColor);
            g2.setStroke(new java.awt.BasicStroke(borderWidth));
            g2.drawRoundRect(0, 0, width - 1, height - 1, cornerRadius, cornerRadius);
        }

        g2.dispose();
        super.paintComponent(g);
    }
}

