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
import java.io.File;
import javax.swing.ImageIcon;
import javax.swing.JPanel;

public class authorization extends JPanel {
    private Image image;

    public authorization() {
        // Non-opaque agar warna latar form dan tema FlatLaf tidak terhalang oleh background default JPanel.
        setOpaque(false);
        image = muatDefaultImage();
    }

    /** 
     * Memperbarui gambar secara langsung dari memori tanpa membaca ulang berkas/resource.
     */
    public void setImage(Image image) {
        this.image = image;
        repaint();
    }

    public void showLoginImage() {
        setResource("/resources/images/Login_image.png");
    }

    public void showSignUpImage() {
        setResource("/resources/images/SignUp_image.png");
    }

    /** 
     * Memuat citra dari classpath aplikasi. Jalur ini digunakan saat aplikasi berjalan
     * baik di lingkungan IDE NetBeans maupun setelah dikemas dalam berkas distribusi JAR.
     */
    public void setResource(String resourcePath) {
        if (resourcePath == null || resourcePath.isBlank()) {
            image = muatDefaultImage();
        } else {
            java.net.URL url = getClass().getResource(resourcePath);
            if (url != null) {
                image = new ImageIcon(url).getImage();
            } else {
                image = muatDefaultImage();
            }
        }
        repaint();
    }

    /** 
     * Mendukung pemuatan fleksibel: memeriksa classpath resource terlebih dahulu,
     * kemudian fallback ke file fisik di disk jika dipanggil dengan absolute path lokal.
     */
    public void setImagePath(String path) {
        if (path == null || path.isBlank()) {
            image = muatDefaultImage();
        } else {
            java.net.URL url = getClass().getResource(path);
            if (url != null) {
                image = new ImageIcon(url).getImage();
            } else {
                File file = new File(path);
                if (file.isFile()) {
                    image = new ImageIcon(path).getImage();
                } else {
                    image = muatDefaultImage();
                }
            }
        }
        repaint();
    }

    /** 
     * Menyediakan URL resource gambar yang dapat diakses oleh komponen lain
     * yang membutuhkan referensi URL (misalnya generator laporan atau dialog eksternal).
     */
    public java.net.URL getImageUrl(String path) {
        if (path == null || path.isBlank()) {
            return getClass().getResource("/resources/images/Login_image.png");
        }
        File file = new File(path);
        if (file.isFile()) {
            try { return file.toURI().toURL(); } catch (Exception ignored) {}
        }
        return getClass().getResource("/resources/images/Login_image.png");
    }

    private Image muatDefaultImage() {
        java.net.URL url = getClass().getResource("/resources/images/Login_image.png");
        return url != null ? new ImageIcon(url).getImage() : null;
    }

    @Override
    protected void paintComponent(Graphics grphcs) {
        super.paintComponent(grphcs);
        if (image == null) return;

        // Buat salinan konteks grafis agar konfigurasi rendering hints tidak memengaruhi komponen Swing lainnya.
        Graphics2D gd = (Graphics2D) grphcs.create();

        // Mengingat resolusi citra asli cukup besar, gunakan interpolasi bilinear dan antialiasing
        // agar gambar terskala secara halus mengikuti dimensi kontainer tanpa terlihat pecah atau bergerigi.
        gd.setRenderingHint(java.awt.RenderingHints.KEY_INTERPOLATION, java.awt.RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        gd.setRenderingHint(java.awt.RenderingHints.KEY_RENDERING, java.awt.RenderingHints.VALUE_RENDER_QUALITY);
        gd.setRenderingHint(java.awt.RenderingHints.KEY_ANTIALIASING, java.awt.RenderingHints.VALUE_ANTIALIAS_ON);

        gd.drawImage(image, 0, 0, getWidth(), getHeight(), null);

        // Bersihkan salinan konteks grafis untuk membebaskan sumber daya native sistem operasi.
        gd.dispose();
    }
}
