/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

/**
 *
 * @author sabil
 */
package utils;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Image;
import java.awt.RenderingHints;
import java.io.File;
import javax.swing.ImageIcon;
import javax.swing.JPanel;

public class Logo extends JPanel {
    private Image image;

    public Logo() {
        image = muatDefaultImage();
    }

    /** Ganti gambar dari path file lokal. Path null/kosong → kembali ke gambar default. */
    public void setImagePath(String path) {
        if (path == null || path.isBlank()) {
            image = muatDefaultImage();
        } else {
            File file = new File(path);
            if (file.isFile()) {
                image = new ImageIcon(path).getImage();
            } else {
                image = muatDefaultImage();
            }
        }
        repaint();
    }

    /** URL gambar yang saat ini ditampilkan (untuk dikirim ke Jasper). null jika menggunakan default. */
    public java.net.URL getImageUrl(String path) {
        if (path == null || path.isBlank()) {
            return getClass().getResource("/resources/images/Logo_Image.png");
        }
        File file = new File(path);
        if (file.isFile()) {
            try { return file.toURI().toURL(); } catch (Exception ignored) {}
        }
        return getClass().getResource("/resources/images/Logo_Image.png");
    }

    private Image muatDefaultImage() {
        java.net.URL url = getClass().getResource("/resources/images/Logo_Image.png");
        return url != null ? new ImageIcon(url).getImage() : null;
    }

    @Override
    protected void paintComponent(Graphics grphcs) {
        super.paintComponent(grphcs);
        if (image == null) return;
        int iw = image.getWidth(this);
        int ih = image.getHeight(this);
        if (iw <= 0 || ih <= 0 || getWidth() <= 0 || getHeight() <= 0) return;
        double scale = Math.min((double) getWidth() / iw, (double) getHeight() / ih);
        int w = Math.max(1, (int) Math.round(iw * scale));
        int h = Math.max(1, (int) Math.round(ih * scale));
        Graphics2D gd = (Graphics2D) grphcs.create();
        try {
            gd.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
            gd.drawImage(image, (getWidth() - w) / 2, (getHeight() - h) / 2, w, h, this);
        } finally {
            gd.dispose();
        }
    }
}
