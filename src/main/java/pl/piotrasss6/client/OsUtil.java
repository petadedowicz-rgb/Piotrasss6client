package pl.piotrasss6.client;

import java.net.URI;
import java.nio.file.Path;

public final class OsUtil {
    private static String os() { return System.getProperty("os.name", "").toLowerCase(); }
    public static void openFolder(Path p) {
        try {
            String o = os();
            if (o.contains("win")) new ProcessBuilder("explorer.exe", p.toString()).start();
            else if (o.contains("mac")) new ProcessBuilder("open", p.toString()).start();
            else new ProcessBuilder("xdg-open", p.toString()).start();
        } catch (Exception e) { Piotrasss6Client.LOGGER.error("Nie można otworzyć folderu", e); }
    }
    public static void openUrl(String url) {
        try {
            URI u = URI.create(url);
            if (!"https".equals(u.getScheme())) return;
            String o = os();
            if (o.contains("win")) new ProcessBuilder("rundll32", "url.dll,FileProtocolHandler", url).start();
            else if (o.contains("mac")) new ProcessBuilder("open", url).start();
            else new ProcessBuilder("xdg-open", url).start();
        } catch (Exception ignored) {}
    }
}
