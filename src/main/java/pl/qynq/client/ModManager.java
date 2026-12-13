package pl.qynq.client;

import com.google.gson.*;
import net.fabricmc.loader.api.*;
import net.fabricmc.loader.api.metadata.ModMetadata;
import net.fabricmc.loader.api.metadata.version.VersionPredicate;

import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * Zarządza plikami JAR w folderze mods. Fabric ładuje mody tylko przy starcie gry, więc
 * włączenie/wyłączenie/usunięcie zewnętrznego moda działa po restarcie (zmiana nazwy .jar <-> .jar.disabled).
 */
public final class ModManager {
    public record Issue(boolean error, String text) {}

    public static class Ext {
        public Path path; public boolean enabled, self, loaded;
        public String id = "", name = "", version = "", desc = "", error;
        public Map<String, List<String>> depends = new LinkedHashMap<>(), breaks = new LinkedHashMap<>(), conflicts = new LinkedHashMap<>();
        public List<String> provides = new ArrayList<>();
        public String env = "*";
        public List<Issue> issues = new ArrayList<>();
        public String file() { return path.getFileName().toString(); }
    }

    public static volatile List<Ext> mods = List.of();
    public static volatile boolean restartRequired, scanning;
    public static final List<String> LOG = Collections.synchronizedList(new ArrayList<>());

    /** Błąd: wpis zaczyna się od "!", menu pokazuje go na czerwono. */
    public static void err(String s) { log("!" + s); }
    public static void log(String s) { LOG.add(s); while (LOG.size() > 20) LOG.remove(0); QynqClient.LOGGER.info("[ModManager] {}", s); }
    public static Path dir() { return FabricLoader.getInstance().getGameDir().resolve("mods"); }

    public static void refresh() {
        if (scanning) return;
        scanning = true;
        CompletableFuture.runAsync(() -> {
            try { mods = scan(); } catch (Throwable t) { err(I18n.t("Błąd skanowania: ") + t); } finally { scanning = false; }
        });
    }

    private static List<Ext> scan() throws Exception {
        List<Ext> out = new ArrayList<>();
        Path d = dir();
        if (!Files.isDirectory(d)) return out;
        try (DirectoryStream<Path> ds = Files.newDirectoryStream(d)) {
            for (Path p : ds) {
                String n = p.getFileName().toString().toLowerCase(Locale.ROOT);
                boolean on = n.endsWith(".jar");
                if (Files.isDirectory(p) || (!on && !n.endsWith(".jar.disabled"))) continue;
                out.add(parse(p, on));
            }
        }
        analyze(out);
        out.sort(Comparator.comparing(e -> e.name.toLowerCase(Locale.ROOT)));
        return out;
    }

    private static String str(JsonObject o, String k) { return o.has(k) && o.get(k).isJsonPrimitive() ? o.get(k).getAsString() : ""; }

    private static Map<String, List<String>> preds(JsonObject o, String k) {
        Map<String, List<String>> m = new LinkedHashMap<>();
        if (!o.has(k) || !o.get(k).isJsonObject()) return m;
        for (var e : o.getAsJsonObject(k).entrySet()) {
            List<String> l = new ArrayList<>();
            if (e.getValue().isJsonArray()) e.getValue().getAsJsonArray().forEach(x -> l.add(x.getAsString()));
            else if (e.getValue().isJsonPrimitive()) l.add(e.getValue().getAsString());
            m.put(e.getKey(), l);
        }
        return m;
    }

    static Ext parse(Path p, boolean enabled) {
        Ext m = new Ext(); m.path = p; m.enabled = enabled; m.name = p.getFileName().toString();
        try (ZipFile zf = new ZipFile(p.toFile())) {
            ZipEntry e = zf.getEntry("fabric.mod.json");
            if (e == null) {
                if (zf.getEntry("META-INF/mods.toml") != null || zf.getEntry("META-INF/neoforge.mods.toml") != null) m.error = I18n.t("Mod Forge/NeoForge - niekompatybilny z Fabric");
                else m.error = I18n.t("Brak fabric.mod.json - to nie jest mod Fabric");
                return m;
            }
            try (Reader r = new InputStreamReader(zf.getInputStream(e), StandardCharsets.UTF_8)) {
                JsonObject o = JsonParser.parseReader(r).getAsJsonObject();
                m.id = str(o, "id"); m.version = str(o, "version"); m.desc = str(o, "description");
                m.name = str(o, "name").isEmpty() ? m.id : str(o, "name");
                m.env = str(o, "environment").isEmpty() ? "*" : str(o, "environment");
                m.depends = preds(o, "depends"); m.breaks = preds(o, "breaks"); m.conflicts = preds(o, "conflicts");
                if (o.has("provides") && o.get("provides").isJsonArray()) o.getAsJsonArray("provides").forEach(x -> m.provides.add(x.getAsString()));
            }
            m.self = QynqClient.ID.equals(m.id);
            m.loaded = !m.id.isEmpty() && FabricLoader.getInstance().isModLoaded(m.id);
        } catch (Exception ex) { m.error = I18n.t("Uszkodzony plik JAR: ") + ex.getMessage(); }
        return m;
    }

    private static Version ver(String s) { try { return Version.parse(s); } catch (Exception e) { return null; } }

    private static boolean match(List<String> preds, Version v) {
        if (preds.isEmpty()) return true;
        for (String p : preds) {
            try { if (VersionPredicate.parse(p).test(v)) return true; } catch (VersionParsingException e) { return true; }
        }
        return false;
    }

    /** Sprawdza zależności i konflikty względem stanu "po restarcie". */
    private static void analyze(List<Ext> list) {
        Set<String> extIds = new HashSet<>();
        for (Ext m : list) if (!m.id.isEmpty()) extIds.add(m.id);
        Map<String, Version> world = new HashMap<>();
        for (ModContainer c : FabricLoader.getInstance().getAllMods()) {
            ModMetadata md = c.getMetadata();
            if (extIds.contains(md.getId())) continue;
            Optional<ModContainer> parent = c.getContainingMod();
            if (parent.isPresent() && extIds.contains(parent.get().getMetadata().getId())) continue;
            world.put(md.getId(), md.getVersion());
            for (String pv : md.getProvides()) world.put(pv, md.getVersion());
        }
        Map<String, List<Ext>> byId = new HashMap<>();
        for (Ext m : list) if (m.enabled && m.error == null && !m.id.isEmpty()) {
            Version v = ver(m.version);
            world.put(m.id, v); for (String pv : m.provides) world.put(pv, v);
            byId.computeIfAbsent(m.id, k -> new ArrayList<>()).add(m);
        }
        world.putIfAbsent("java", ver(System.getProperty("java.specification.version", "21")));

        for (Ext m : list) {
            if (m.error != null) { m.issues.add(new Issue(true, m.error)); continue; }
            if (!m.enabled) continue;
            for (var d : m.depends.entrySet()) {
                if (!world.containsKey(d.getKey())) m.issues.add(new Issue(true, I18n.t("Brakuje zależności: ") + d.getKey() + " " + String.join(I18n.t(" lub "), d.getValue())));
                else { Version v = world.get(d.getKey()); if (v != null && !match(d.getValue(), v)) m.issues.add(new Issue(true, I18n.t("Zła wersja ") + d.getKey() + I18n.t(": wymagana ") + String.join(I18n.t(" lub "), d.getValue()) + I18n.t(", jest ") + v.getFriendlyString())); }
            }
            for (var d : m.breaks.entrySet()) {
                Version v = world.get(d.getKey());
                if (world.containsKey(d.getKey()) && v != null && match(d.getValue(), v)) m.issues.add(new Issue(true, I18n.t("Niekompatybilny z ") + d.getKey() + " " + v.getFriendlyString()));
            }
            for (var d : m.conflicts.entrySet()) {
                Version v = world.get(d.getKey());
                if (world.containsKey(d.getKey()) && v != null && match(d.getValue(), v)) m.issues.add(new Issue(false, I18n.t("Możliwy konflikt z ") + d.getKey()));
            }
            if (byId.getOrDefault(m.id, List.of()).size() > 1) m.issues.add(new Issue(true, I18n.t("Duplikat ID '") + m.id + I18n.t("' - zostaw tylko jeden plik")));
            if (m.env.equals("server")) m.issues.add(new Issue(false, I18n.t("Mod tylko serwerowy - nie zadziała na kliencie")));
        }
    }

    public static List<String> dependents(Ext target) {
        List<String> r = new ArrayList<>();
        for (Ext m : mods) if (m != target && m.enabled && m.error == null && (m.depends.containsKey(target.id) || target.provides.stream().anyMatch(m.depends::containsKey))) r.add(m.name);
        return r;
    }

    public static void setEnabled(Ext m, boolean enable) {
        if (m.self) { err(I18n.t("Nie można wyłączyć samego klienta.")); return; }
        try {
            String n = m.file();
            Path target = enable ? m.path.resolveSibling(n.replaceAll("(?i)\\.disabled$", "")) : m.path.resolveSibling(n + ".disabled");
            if (Files.exists(target)) { err(I18n.t("Plik docelowy już istnieje: ") + target.getFileName()); return; }
            if (!enable) { List<String> dep = dependents(m); if (!dep.isEmpty()) log(I18n.f("Uwaga: od %s zależą: %s", m.name, String.join(", ", dep))); }
            Files.move(m.path, target);
            restartRequired = true; log((enable ? I18n.t("Włączono: ") : I18n.t("Wyłączono: ")) + m.name + I18n.t(" (restart wymagany)"));
        } catch (Exception e) { err(I18n.t("Nie udało się zmienić pliku (może być zablokowany przez grę): ") + e.getMessage()); }
        refresh();
    }

    public static void delete(Ext m) {
        if (m.self) { err(I18n.t("Nie można usunąć samego klienta.")); return; }
        try { Files.delete(m.path); restartRequired = true; log(I18n.t("Usunięto: ") + m.file() + I18n.t(" (restart wymagany)")); }
        catch (Exception e) { err(I18n.t("Nie udało się usunąć (plik zablokowany?). Najpierw wyłącz mod i zamknij grę: ") + e.getMessage()); }
        refresh();
    }

    public static void install(Path src) {
        try {
            if (!src.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".jar")) { err(I18n.t("To nie jest plik .jar: ") + src.getFileName()); return; }
            Ext probe = parse(src, true);
            if (probe.error != null) { err(I18n.t("Odrzucono ") + src.getFileName() + ": " + probe.error); return; }
            Path target = dir().resolve(src.getFileName());
            if (Files.exists(target)) { err(I18n.t("Już istnieje: ") + target.getFileName()); return; }
            Files.createDirectories(dir());
            Files.copy(src, target);
            restartRequired = true; log(I18n.t("Zainstalowano: ") + probe.name + " " + probe.version + I18n.t(" (restart wymagany)"));
        } catch (Exception e) { err(I18n.t("Błąd instalacji: ") + e.getMessage()); }
        refresh();
    }
}
