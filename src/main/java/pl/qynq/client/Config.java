package pl.qynq.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.*;

/** Konfiguracja zapisywana w config/qynqclient.json. */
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
    public int swordIdle = 35, swordAngle = 125;   // stopnie
    public int swordScale = 60, swordX = -28, swordY = 20;   // skala w %, przesunięcie w setnych jednostki
    public int swordDip = 20;    // ile % standardowego opuszczania przedmiotu po ataku zostaje (0 = wcale)
    // zapisane układy ekwipunku
    public Map<String, List<InventoryLayout.Entry>> layouts = new LinkedHashMap<>();
    public String eqActive = "";
    public boolean eqAuto = false;            // automatyczne układanie po otwarciu enderchestu
    public int eqDelay = 2;                   // ticków między kliknięciami
    public List<String> eqKeywords = new ArrayList<>(List.of("ender", "enderchest", "skrzynia endu"));
    public int animTarget = 2;   // 0 miecze, 1 miecze i narzędzia, 2 wszystkie przedmioty
    public int cfgRev = 0;
    public String lang = "pl";
    public java.util.List<KeyCommands.Bind> keyCmds = new java.util.ArrayList<>();
    public int lowFire = 30;        // obniżenie ognia w setnych jednostki (30 = 0,3)
    public boolean perfBgLimit = true;
    public int perfPreset = 1;
    public Map<String, Integer> perfBackup = new HashMap<>();   // pl, en, es, de, fr, pt, ru
    public boolean swordNoVanilla = true;
    // freelook
    public boolean freelookToggle = false, freelookThirdPerson = true;
    public List<String> ggPatterns = new ArrayList<>(List.of(
            "you won", "victory!", "has won the game", "winner:", "you have won", "game over"));

    public static Config I = new Config();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static boolean dirty;
    private static long lastSave;

    private static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("qynqclient.json"); }

    public static void load() {
        try {
            Path f = file();
            Path legacy = f.resolveSibling("piotrasss6client.json");   // config ze starej nazwy klienta
            if (!Files.exists(f) && Files.exists(legacy)) Files.copy(legacy, f);
            if (Files.exists(f)) {
                Config c = GSON.fromJson(Files.readString(f, StandardCharsets.UTF_8), Config.class);
                if (c != null) I = c;
            }
        } catch (Exception e) {
            QynqClient.LOGGER.error("Nie można wczytać configu, używam domyślnego", e);
            try { Files.move(file(), file().resolveSibling("qynqclient.json.broken"), StandardCopyOption.REPLACE_EXISTING); } catch (Exception ignored) {}
        }
        if (I.hud == null) I.hud = new LinkedHashMap<>();
        if (I.modules == null) I.modules = new LinkedHashMap<>();
        if (I.profiles == null) I.profiles = new LinkedHashMap<>();
        if (I.ggPatterns == null) I.ggPatterns = new ArrayList<>();
        if (I.layouts == null) I.layouts = new LinkedHashMap<>();
        if (I.eqKeywords == null) I.eqKeywords = new ArrayList<>();
        if (I.eqActive == null) I.eqActive = "";
        if (I.lang == null) I.lang = "pl";
        if (I.keyCmds == null) I.keyCmds = new java.util.ArrayList<>();
        if (I.perfBackup == null) I.perfBackup = new HashMap<>();
        if (I.cfgRev < 2) {   // migracja: nowe domyślne ustawienia animacji miecza (starsze wartości dawały zły wygląd)
            I.swordIdle = 35; I.swordAngle = 125; I.swordScale = 60; I.swordX = -28; I.swordY = 20; I.cfgRev = 2; dirty = true;
        }
    }

    public static void dirty() { dirty = true; }

    public static void tick() { if (dirty && System.currentTimeMillis() - lastSave > 2000) save(); }

    public static synchronized void save() {
        if (!dirty) return;
        dirty = false; lastSave = System.currentTimeMillis();
        try {
            Path f = file();
            Files.createDirectories(f.getParent());
            Path tmp = f.resolveSibling("qynqclient.json.tmp");
            Files.writeString(tmp, GSON.toJson(I), StandardCharsets.UTF_8);
            Files.move(tmp, f, StandardCopyOption.REPLACE_EXISTING);
        } catch (Exception e) {
            QynqClient.LOGGER.error("Nie można zapisać configu", e);
        }
    }
}
