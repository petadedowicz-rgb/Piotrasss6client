package pl.qynq.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.SimpleOption;

import java.util.HashMap;

/** Presety grafiki (zwykłe opcje gry, z kopią zapasową) oraz limit FPS, gdy okno jest w tle. */
public final class Performance {
    public static final String[] PRESETS = {"Wydajność", "Zbalansowany", "Jakość"};
    public static String status = "";
    private static boolean bgLimited;
    private static int savedFps;

    // zasięg renderowania, symulacji, skala odległości jednostek (x10), cząsteczki, chmury, grafika, blend biomów, mipmapy, cienie, vsync, max FPS
    private static final int[][] P = {
            {8, 6, 5, 2, 0, 0, 1, 2, 0, 0, 260},
            {12, 8, 10, 1, 1, 0, 3, 2, 1, 0, 260},
            {16, 12, 15, 0, 2, 1, 5, 4, 1, 0, 260}};
    // opcje wyliczeniowe ustawiamy po numerze (ordinal), żeby nie zależeć od położenia klas w mappingach:
    // cząsteczki: 0 wszystkie, 1 zmniejszone, 2 minimalne; chmury: 0 wył., 1 szybkie, 2 ładne; grafika: 0 szybka, 1 ładna
    private static int ord(SimpleOption<?> opt) { return ((Enum<?>) opt.getValue()).ordinal(); }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void setEnum(SimpleOption opt, int ordinal) {
        Object[] all = ((Enum) opt.getValue()).getDeclaringClass().getEnumConstants();
        opt.setValue(all[Math.max(0, Math.min(ordinal, all.length - 1))]);
    }

    private static void backup(GameOptions o) {
        var b = new HashMap<String, Integer>();
        b.put("view", o.getViewDistance().getValue());
        b.put("sim", o.getSimulationDistance().getValue());
        b.put("ent", (int) Math.round(o.getEntityDistanceScaling().getValue() * 10));
        b.put("part", ord(o.getParticles()));
        b.put("cloud", ord(o.getCloudRenderMode()));
        b.put("gfx", Math.min(1, ord(o.getGraphicsMode())));
        b.put("blend", o.getBiomeBlendRadius().getValue());
        b.put("mip", o.getMipmapLevels().getValue());
        b.put("shadow", o.getEntityShadows().getValue() ? 1 : 0);
        b.put("vsync", o.getEnableVsync().getValue() ? 1 : 0);
        b.put("fps", bgLimited ? savedFps : o.getMaxFps().getValue());
        Config.I.perfBackup = b; Config.dirty();
    }

    public static void apply(MinecraftClient mc, int preset) {
        GameOptions o = mc.options;
        if (o == null) return;
        int[] p = P[Math.floorMod(preset, P.length)];
        backup(o);
        set(o, p[0], p[1], p[2], p[3], p[4], p[5], p[6], p[7], p[8] == 1, p[9] == 1, p[10]);
        status = I18n.t("Zastosowano preset: ") + I18n.t(PRESETS[Math.floorMod(preset, P.length)]);
    }

    public static void restore(MinecraftClient mc) {
        GameOptions o = mc.options;
        var b = Config.I.perfBackup;
        if (o == null || b == null || b.isEmpty()) { status = I18n.t("Brak zapisanych poprzednich ustawień."); return; }
        set(o, b.get("view"), b.get("sim"), b.get("ent"), b.get("part"), b.get("cloud"), b.get("gfx"),
                b.get("blend"), b.get("mip"), b.get("shadow") == 1, b.get("vsync") == 1, b.get("fps"));
        status = I18n.t("Przywrócono poprzednie ustawienia.");
    }

    private static void set(GameOptions o, int view, int sim, int ent, int part, int cloud, int gfx,
                            int blend, int mip, boolean shadows, boolean vsync, int fps) {
        o.getViewDistance().setValue(view);
        o.getSimulationDistance().setValue(sim);
        o.getEntityDistanceScaling().setValue(ent / 10.0);
        setEnum(o.getParticles(), part);
        setEnum(o.getCloudRenderMode(), cloud);
        setEnum(o.getGraphicsMode(), gfx);
        o.getBiomeBlendRadius().setValue(blend);
        o.getMipmapLevels().setValue(mip);
        o.getEntityShadows().setValue(shadows);
        o.getEnableVsync().setValue(vsync);
        o.getMaxFps().setValue(fps);
        o.write();
    }

    /** Gdy okno gry jest w tle, ogranicza FPS (oszczędza GPU/CPU i baterię); po powrocie przywraca wartość. */
    public static void tick(MinecraftClient mc) {
        if (mc.options == null) return;
        boolean want = Modules.on("performance") && Config.I.perfBgLimit && !mc.isWindowFocused();
        var fps = mc.options.getMaxFps();
        if (want && !bgLimited) { savedFps = fps.getValue(); fps.setValue(15); bgLimited = true; }
        else if (!want && bgLimited) { fps.setValue(savedFps); bgLimited = false; }
    }

    public static void shutdown(MinecraftClient mc) {
        if (bgLimited && mc.options != null) { mc.options.getMaxFps().setValue(savedFps); bgLimited = false; }
    }
}
