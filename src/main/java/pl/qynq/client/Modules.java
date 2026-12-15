package pl.qynq.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.client.util.InputUtil;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.lwjgl.glfw.GLFW;
import pl.qynq.client.mixin.SimpleOptionAccessor;

import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import java.util.stream.Stream;

/** Wbudowane moduły klienta. Moduły HUD są sterowane przez konfigurację elementów HUD. */
public final class Modules {
    public record Def(String id, String name, String desc, boolean def) {}

    public static final List<Def> ALL = List.of(
            new Def("keystrokes", "Keystrokes", "WASD, LPM, PPM i SPACE na ekranie", true),
            new Def("fps", "FPS Counter", "Licznik klatek na sekundę", true),
            new Def("cps", "CPS Counter", "Kliknięcia na sekundę", true),
            new Def("ping", "Ping Display", "Opóźnienie do serwera", true),
            new Def("coords", "Coordinates HUD", "Współrzędne XYZ i kierunek patrzenia", true),
            new Def("biome", "Biome & World", "Informacje o biomie i wymiarze", false),
            new Def("armor", "Armor HUD", "Pancerz z wytrzymałością", true),
            new Def("effects", "Potion Effects", "Aktywne efekty mikstur", true),
            new Def("zoom", "Zoom", "Przytrzymaj klawisz (domyślnie C), aby przybliżyć", true),
            new Def("sprint", "Toggle Sprint", "Klawisz V włącza/wyłącza stały sprint", false),
            new Def("fullbright", "Fullbright", "Pełna jasność (klawisz B)", false),
            new Def("screenshots", "Screenshot Manager", "Klawisze: otwórz folder zrzutów / usuń ostatni zrzut", true),
            new Def("crosshair", "Custom Crosshair", "Własny celownik (styl/rozmiar/kolor w Settings)", false),
            new Def("autogg", "Auto GG", "Wysyła wiadomość po wykryciu końca gry na czacie", false),
            new Def("freelook", "Freelook", "Przytrzymaj Left Alt i rozglądaj się bez obracania postaci", true),
            new Def("armorwarning", "Armor Warning", "Ostrzeżenie na środku ekranu, gdy pancerz się kończy", true),
            new Def("keycmds", "Key Commands", "Klawisze przypisane do komend i wiadomości (zakładka KLAWISZE)", true),
            new Def("lowfire", "Low Fire", "Niski ogień: ogień na ekranie zasłania mniej widoku", true),
            new Def("performance", "Performance", "Limit FPS w tle i presety grafiki (Settings → WYDAJNOŚĆ)", true),
            new Def("eqlayout", "Inventory Layout", "Zapisz układ ekwipunku i układaj go ze skrzyni/enderchestu (przyciski EQ w oknach)", true),
            new Def("swordanim", "Item Animation", "Mały przedmiot w ręce i zamach: miecz/narzędzia/wszystko", true));

    public static KeyBinding ZOOM, SPRINT, FULLBRIGHT, SS_FOLDER, SS_DELETE, FREELOOK;

    // ---- stan ----
    private static boolean zoomActive, fbApplied;
    private static int origFov; private static double origSens, origGamma = 1.0;
    private static float zoomCur = 1f; private static long zoomLast;
    private static int ggPending = -1; private static long ggLast;
    private static long deleteConfirm;

    private static KeyBinding key(String n, int code) {
        return KeyBindingHelper.registerKeyBinding(new KeyBinding("key.qynqclient." + n, InputUtil.Type.KEYSYM, code, "category.qynqclient"));
    }

    public static void init() {
        FREELOOK = key("freelook", GLFW.GLFW_KEY_LEFT_ALT);
        ZOOM = key("zoom", GLFW.GLFW_KEY_C);
        SPRINT = key("sprint", GLFW.GLFW_KEY_V);
        FULLBRIGHT = key("fullbright", GLFW.GLFW_KEY_B);
        SS_FOLDER = key("ss_folder", GLFW.GLFW_KEY_UNKNOWN);
        SS_DELETE = key("ss_delete", GLFW.GLFW_KEY_UNKNOWN);
        ClientTickEvents.END_CLIENT_TICK.register(Modules::tick);
        WorldRenderEvents.START.register(ctx -> zoomFrame());
        ClientReceiveMessageEvents.GAME.register((msg, overlay) -> {
            if (overlay || !on("autogg")) return;
            String s = msg.getString().toLowerCase(Locale.ROOT);
            for (String p : Config.I.ggPatterns)
                if (!p.isBlank() && s.contains(p.toLowerCase(Locale.ROOT))) {
                    if (System.currentTimeMillis() - ggLast > 15000 && ggPending < 0) ggPending = Math.max(0, Config.I.ggDelayTicks);
                    return;
                }
        });
    }

    // ---- stan włączenia ----
    public static boolean on(String id) {
        for (Hud.Element e : Hud.ALL) if (e.id.equals(id)) return e.cfg().enabled;
        Boolean b = Config.I.modules.get(id);
        if (b != null) return b;
        for (Def d : ALL) if (d.id.equals(id)) return d.def;
        return false;
    }

    public static void set(String id, boolean v) {
        for (Hud.Element e : Hud.ALL) if (e.id.equals(id)) { e.cfg().enabled = v; Config.dirty(); return; }
        Config.I.modules.put(id, v); Config.dirty();
        if (id.equals("fullbright")) applyFullbright(v);
        if (id.equals("sprint") && !v) { MinecraftClient mc = MinecraftClient.getInstance(); if (mc.options != null) mc.options.sprintKey.setPressed(false); }
    }

    private static void toast(MinecraftClient mc, String name, boolean v) {
        if (mc.player != null)
            mc.player.sendMessage(Text.literal(name + ": ").formatted(Formatting.YELLOW).append(Text.literal(v ? "ON" : "OFF").formatted(v ? Formatting.GREEN : Formatting.RED)), true);
    }
    private static void msg(MinecraftClient mc, String s) { if (mc.player != null) mc.player.sendMessage(Text.literal(s).formatted(Formatting.YELLOW), false); }

    @SuppressWarnings("unchecked")
    private static <T> void raw(SimpleOption<T> o, T v) { ((SimpleOptionAccessor<T>) (Object) o).piotr$setRaw(v); }

    // ---- tick ----
    private static void tick(MinecraftClient mc) {
        Config.tick();
        Performance.tick(mc);
        Freelook.tick(mc);
        if (mc.player == null || mc.options == null) return;
        armorTick(mc);
        KeyCommands.tick(mc);
        while (SPRINT.wasPressed()) { set("sprint", !on("sprint")); toast(mc, "Toggle Sprint", on("sprint")); }
        while (FULLBRIGHT.wasPressed()) { set("fullbright", !on("fullbright")); toast(mc, "Fullbright", on("fullbright")); }
        while (SS_FOLDER.wasPressed()) if (on("screenshots")) OsUtil.openFolder(screenshotDir());
        while (SS_DELETE.wasPressed()) if (on("screenshots")) deleteLastScreenshot(mc);

        if (on("sprint")) mc.options.sprintKey.setPressed(mc.options.forwardKey.isPressed() && !mc.player.isSneaking());
        if (on("fullbright") && !fbApplied) applyFullbright(true);

        if (ggPending >= 0 && ggPending-- == 0) {
            ggLast = System.currentTimeMillis();
            String m = Config.I.ggMessage;
            if (!m.isBlank() && mc.getNetworkHandler() != null) {
                if (m.startsWith("/")) mc.getNetworkHandler().sendChatCommand(m.substring(1));
                else mc.getNetworkHandler().sendChatMessage(m);
            }
        }
    }

    // ---- fullbright ----
    private static void applyFullbright(boolean v) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options == null) return;
        if (v) {
            if (!fbApplied) { origGamma = Math.min(1.0, mc.options.getGamma().getValue()); fbApplied = true; }
            raw(mc.options.getGamma(), 16.0);
        } else if (fbApplied) { raw(mc.options.getGamma(), origGamma); fbApplied = false; }
    }

    // ---- zoom (co klatkę, płynny) ----
    private static void zoomFrame() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options == null) { zoomActive = false; return; }
        boolean want = on("zoom") && ZOOM.isPressed() && mc.currentScreen == null;
        if (!zoomActive && !want) return;
        long now = System.nanoTime();
        if (!zoomActive) { origFov = mc.options.getFov().getValue(); origSens = mc.options.getMouseSensitivity().getValue(); zoomActive = true; zoomCur = 1f; zoomLast = now; }
        float dt = Math.min(.1f, (now - zoomLast) / 1e9f); zoomLast = now;
        float target = want ? Math.max(1f, Config.I.zoomFactor) : 1f;
        zoomCur = Config.I.zoomSmooth ? zoomCur + (target - zoomCur) * (1f - (float) Math.exp(-dt * 18f)) : target;
        if (!want && Math.abs(zoomCur - 1f) < 0.02f) { zoomStop(mc); return; }
        int fov = Math.max(1, Math.round(origFov / zoomCur));
        raw(mc.options.getFov(), fov);
        raw(mc.options.getMouseSensitivity(), origSens * fov / origFov);
    }
    private static void zoomStop(MinecraftClient mc) {
        raw(mc.options.getFov(), origFov); raw(mc.options.getMouseSensitivity(), origSens); zoomActive = false;
    }

    public static void shutdown() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.options == null) return;
        Freelook.stop(mc);
        Performance.shutdown(mc);
        if (zoomActive) zoomStop(mc);
        if (fbApplied) applyFullbright(false);
    }

    // ---- celownik ----
    public static void hudRender(DrawContext c, MinecraftClient mc) {
        if (on("armorwarning")) drawWarning(c, mc);
        drawCrosshair(c, mc);
    }

    // ---- ostrzeżenie o kończącym się pancerzu ----
    private static final String[] PIECE = {"Hełm", "Napierśnik", "Spodnie", "Buty"};
    private static final boolean[] low = new boolean[4];
    private static final float[] lastPct = new float[4];
    private static String warnTitle, warnSub;
    private static long warnUntil, warnLast;

    private static void warn(String title, String sub) {
        warnTitle = title; warnSub = sub;
        warnLast = System.currentTimeMillis();
        warnUntil = warnLast + Config.I.warnSeconds * 1000L;
    }
    public static void testWarning() { warn(I18n.t("! PANCERZ SIĘ KOŃCZY !"), I18n.f("%s: %d%% wytrzymałości", I18n.t("Hełm"), 12)); }

    private static final Item[] lastItem = new Item[4];
    private static final int[] lastDamage = new int[4], pend = new int[4];
    private static Object lastPlayer;
    private static boolean skipWarn;

    private static boolean foundInInventory(MinecraftClient mc, Item it, int dmg) {
        if (it == null) return false;
        var inv = mc.player.getInventory();
        for (int s = 0; s < inv.size(); s++) { ItemStack st = inv.getStack(s); if (st.getItem() == it && st.getDamage() == dmg) return true; }
        ItemStack cur = mc.player.currentScreenHandler.getCursorStack();
        return cur.getItem() == it && cur.getDamage() == dmg;
    }

    private static void resetArmorState() { Arrays.fill(low, false); Arrays.fill(pend, 0); Arrays.fill(lastPct, 100f); skipWarn = true; }

    private static void armorTick(MinecraftClient mc) {
        if (!on("armorwarning")) { resetArmorState(); return; }
        // nowy gracz (respawn, zmiana wymiaru, wejście na serwer) lub śmierć: zeruj stan, żeby nie było fałszywych alarmów
        if (mc.player != lastPlayer || !mc.player.isAlive()) { lastPlayer = mc.player; resetArmorState(); return; }
        long now = System.currentTimeMillis();
        for (int i = 0; i < 4; i++) {
            ItemStack s = mc.player.getEquippedStack(Hud.Armor.S[i]);
            boolean has = !s.isEmpty() && s.isDamageable();
            float p = has ? 100f * (s.getMaxDamage() - s.getDamage()) / s.getMaxDamage() : -1f;
            boolean isLow = has && p <= Config.I.warnPercent;

            // "zniszczony" tylko, gdy element zniknął BEZ otwierania ekwipunku i nie leży w ekwipunku/na kursorze
            if (pend[i] > 0) {
                if (has || mc.currentScreen != null || foundInInventory(mc, lastItem[i], lastDamage[i])) pend[i] = 0;
                else if (--pend[i] == 0) warn(I18n.t("! PANCERZ ZNISZCZONY !"), I18n.f("%s się zepsuł", I18n.t(PIECE[i])));
            } else if (!has && low[i] && lastPct[i] <= 5f && mc.currentScreen == null) {
                pend[i] = 6;     // ~0,3 s na dojście pakietów z serwera
            }

            if (isLow && !skipWarn && (!low[i] || (Config.I.warnRepeat && now - warnLast > 30000)))
                warn(I18n.t("! PANCERZ SIĘ KOŃCZY !"), I18n.f("%s: %d%% wytrzymałości", I18n.t(PIECE[i]), Math.round(p)));
            low[i] = isLow;
            if (has) { lastPct[i] = p; lastItem[i] = s.getItem(); lastDamage[i] = s.getDamage(); }
        }
        skipWarn = false;
    }

    private static void drawWarning(DrawContext c, MinecraftClient mc) {
        long now = System.currentTimeMillis();
        if (warnTitle == null || now >= warnUntil || mc.currentScreen != null) return;
        long left = warnUntil - now;
        if (left > 1000 && (now / 300) % 2 == 1) return;          // miganie
        int al = left < 1000 ? (int) (255 * left / 1000f) : 255;   // wygaszanie
        if (al < 8) return;
        int W = mc.getWindow().getScaledWidth(), H = mc.getWindow().getScaledHeight();
        var tr = mc.textRenderer; var m = c.getMatrices();
        m.push(); m.translate(W / 2f, H / 2f - 48f, 0f); m.scale(2f, 2f, 1f);
        c.drawText(tr, warnTitle, -tr.getWidth(warnTitle) / 2, 0, (al << 24) | 0xFF4444, true);
        m.pop();
        c.drawText(tr, warnSub, W / 2 - tr.getWidth(warnSub) / 2, H / 2 - 48 + 20, (al << 24) | 0xFFFFFF, true);
    }

    private static void drawCrosshair(DrawContext c, MinecraftClient mc) {
        if (!on("crosshair") || mc.currentScreen != null || !mc.options.getPerspective().isFirstPerson()) return;
        Config k = Config.I;
        int cx = mc.getWindow().getScaledWidth() / 2, cy = mc.getWindow().getScaledHeight() / 2;
        int col = 0xFF000000 | (k.crossColor & 0xFFFFFF), s = Math.max(1, k.crossSize), g = Math.max(0, k.crossGap), t = Math.max(1, k.crossThickness);
        int h = t / 2;
        List<int[]> r = new ArrayList<>();
        switch (k.crossStyle) {
            case 1 -> { int d = Math.max(1, s / 2); r.add(new int[]{cx - d / 2, cy - d / 2, cx - d / 2 + d, cy - d / 2 + d}); }
            case 2 -> {
                for (int dy = -s; dy <= s; dy++) {
                    int xo = (int) Math.sqrt(s * s - dy * dy), xi = Math.abs(dy) < s - t ? (int) Math.sqrt((s - t) * (s - t) - dy * dy) : -1;
                    if (xi < 0) r.add(new int[]{cx - xo, cy + dy, cx + xo + 1, cy + dy + 1});
                    else { r.add(new int[]{cx - xo, cy + dy, cx - xi, cy + dy + 1}); r.add(new int[]{cx + xi + 1, cy + dy, cx + xo + 1, cy + dy + 1}); }
                }
            }
            case 3 -> {
                r.add(new int[]{cx - s, cy - s, cx + s + 1, cy - s + t}); r.add(new int[]{cx - s, cy + s + 1 - t, cx + s + 1, cy + s + 1});
                r.add(new int[]{cx - s, cy - s + t, cx - s + t, cy + s + 1 - t}); r.add(new int[]{cx + s + 1 - t, cy - s + t, cx + s + 1, cy + s + 1 - t});
            }
            default -> {
                r.add(new int[]{cx - g - s, cy - h, cx - g, cy - h + t}); r.add(new int[]{cx + g + 1, cy - h, cx + g + 1 + s, cy - h + t});
                r.add(new int[]{cx - h, cy - g - s, cx - h + t, cy - g}); r.add(new int[]{cx - h, cy + g + 1, cx - h + t, cy + g + 1 + s});
            }
        }
        for (int[] q : r) c.fill(q[0] - 1, q[1] - 1, q[2] + 1, q[3] + 1, 0xFF000000);
        for (int[] q : r) c.fill(q[0], q[1], q[2], q[3], col);
    }

    // ---- zrzuty ekranu ----
    public static Path screenshotDir() { return MinecraftClient.getInstance().runDirectory.toPath().resolve("screenshots"); }

    public static String screenshotStats() {
        try (Stream<Path> s = Files.list(screenshotDir())) {
            List<Path> l = s.filter(p -> p.toString().toLowerCase().endsWith(".png")).toList();
            long b = 0; for (Path p : l) b += Files.size(p);
            return I18n.f("%d zrzutów, %d MB", l.size(), b / 1024 / 1024);
        } catch (IOException e) { return I18n.t("brak folderu zrzutów"); }
    }

    public static void deleteLastScreenshot(MinecraftClient mc) {
        long now = System.currentTimeMillis();
        if (now - deleteConfirm > 3000) { deleteConfirm = now; msg(mc, I18n.t("Screenshot Manager: użyj ponownie w ciągu 3 s, aby usunąć ostatni zrzut.")); return; }
        deleteConfirm = 0;
        try (Stream<Path> s = Files.list(screenshotDir())) {
            Optional<Path> last = s.filter(p -> p.toString().toLowerCase().endsWith(".png")).max(Comparator.comparingLong(p -> p.toFile().lastModified()));
            if (last.isEmpty()) { msg(mc, I18n.t("Brak zrzutów ekranu.")); return; }
            Files.delete(last.get()); msg(mc, I18n.t("Usunięto: ") + last.get().getFileName());
        } catch (IOException e) { msg(mc, I18n.t("Nie udało się usunąć zrzutu: ") + e.getMessage()); }
    }
}
