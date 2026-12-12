package pl.piotrasss6.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;

/** Konfiguracja zapisywana w config/piotrasss6client.json. */
public final class Config {
    public static class El {
        public boolean enabled = true;
        public float x, y, scale = 1f, opacity = 1f;
        public int color = 0xFFD60A;
        public boolean bg = true;
        public El copy() {
            El e = new El(); e.enabled = enabled; e.x = x; e.y = y; e.scale = scale;
            e.opacity = opacity; e.color = color; e.bg = bg; return e;
        }
    }

    public Map<String, El> hud = new LinkedHashMap<>();
    public Map<String, Boolean> modules = new LinkedHashMap<>();
    public Map<String, Map<String, El>> profiles = new LinkedHashMap<>();
    public float zoomFactor = 4f;
    public boolean zoomSmooth = true;
    public int crossStyle = 0;      // 0 krzyż, 1 kropka, 2 koło, 3 kwadrat
    public int crossSize = 5, crossGap = 3, crossThickness = 1;
    public int crossColor = 0xFFD60A;
    public String ggMessage = "gg";
    public int ggDelayTicks = 20;
    // tło menu
    public int menuTheme = 0, menuDim = 70;
    // armor hud
    public boolean armorHorizontal = false, armorHand = false;
    public int armorText = 0;                 // 0 wytrzymałość, 1 procent, 2 brak
    // ostrzeżenie o kończącym się pancerzu
    public int warnPercent = 15, warnSeconds = 5;
    public boolean warnRepeat = true;
    // animacja miecza
    public int swordIdle = 0, swordAngle = 90;
    public boolean swordNoVanilla = true;
    // freelook
    public boolean freelookToggle = false, freelookThirdPerson = true;
    public List<String> ggPatterns = new ArrayList<>(List.of(
            "you won", "victory!", "has won the game", "winner:", "you have won", "game over"));

    public static Config I = new Config();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static boolean dirty;
    private static long lastSave;

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("piotrasss6client.json"); }

    public static void load() {
        try {
            Path f = file();
            if (Files.exists(f)) {
                Config c = GSON.fromJson(Files.readString(f, StandardCharsets.UTF_8), Config.class);
                if (c != null) I = c;
            }
        } catch (Exception e) {
            Piotrasss6Client.LOGGER.error("Nie można wczytać configu, używam domyślnego", e);
            try { Files.move(file(), file().resolveSibling("piotrasss6client.json.broken"), StandardCopyOption.REPLACE_EXISTING); } catch (Exception ignored) {}
        }
        if (I.hud == null) I.hud = new LinkedHashMap<>();
        if (I.modules == null) I.modules = new LinkedHashMap<>();
        if (I.profiles == null) I.profiles = new LinkedHashMap<>();
        if (I.ggPatterns == null) I.ggPatterns = new ArrayList<>();
    }

    public static void dirty() { dirty = true; }

    public static void tick() { if (dirty && System.currentTimeMillis() - lastSave > 2000) save(); }

    public static synchronized void save() {
        if (!dirty) return;
        dirty = false; lastSave = System.currentTimeMillis();
        try {
            Path f = file();
            Files.createDirectories(f.getParent());
            Path tmp = f.resolveSibling("piotrasss6client.json.tmp");
            Files.writeString(tmp, GSON.toJson(I), StandardCharsets.UTF_8);
            Files.move(tmp, f, StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            Piotrasss6Client.LOGGER.error("Nie można zapisać configu", e);
        }
    }
}
