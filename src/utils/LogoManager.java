package utils;

import java.io.File;
import java.net.URL;
import java.util.prefs.Preferences;

public final class LogoManager {

    private static final Preferences PREFS = Preferences.userNodeForPackage(LogoManager.class);
    private static final String KEY_LOGO_PATH = "logo_koperasi_path";

    private LogoManager() {}

    public static void simpanPath(String path) {
        if (path == null || path.isBlank()) {
            PREFS.remove(KEY_LOGO_PATH);
        } else {
            PREFS.put(KEY_LOGO_PATH, path);
        }
    }

    public static String getPath() {
        String path = PREFS.get(KEY_LOGO_PATH, null);
        if (path == null) return null;
        File file = new File(path);
        return file.isFile() ? path : null;
    }

    public static URL getUrl(Class<?> caller) {
        String path = getPath();
        if (path != null) {
            try {
                return new File(path).toURI().toURL();
            } catch (Exception ignored) {}
        }
        return caller.getResource("/resources/images/Logo_Image.png");
    }
}
