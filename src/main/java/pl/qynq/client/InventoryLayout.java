package pl.qynq.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.screen.GenericContainerScreenHandler;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.ShulkerBoxScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

import java.util.*;

/**
 * Zapisane układy ekwipunku. Układ zapamiętuje, jaki przedmiot (id + własna nazwa) ma leżeć w którym slocie.
 * "Ułóż" wyciąga brakujące przedmioty ze skrzyni (np. enderchestu) i rozkłada je w ekwipunku zwykłymi
 * kliknięciami (jak ręcznie), z opóźnieniem między kliknięciami.
 */
public final class InventoryLayout {
    public static class Entry {
        public int slot;            // indeks w ekwipunku gracza: 0-8 hotbar, 9-35 reszta
        public String id = "";
        public String name = "";    // własna nazwa (np. z serwera), pusta jeśli brak
        public int count = 1;
    }

    private static final ArrayDeque<int[]> ops = new ArrayDeque<>();
    private static final Set<Integer> tried = new HashSet<>();
    private static final List<String> missing = new ArrayList<>();
    private static HandledScreen<?> screen, autoScreen;
    private static boolean running;
    private static int wait, clicks, pendingAuto;

    public static void init() {
        ClientTickEvents.END_CLIENT_TICK.register(InventoryLayout::tick);
        ScreenEvents.AFTER_INIT.register((mc, scr, w, h) -> {
            if (!(scr instanceof HandledScreen<?> hs) || scr instanceof CreativeInventoryScreen || !Modules.on("eqlayout")) return;
            if (!supported(hs.getScreenHandler())) return;
            var btns = Screens.getButtons(scr);
            String saveLbl = I18n.t("Zapisz EQ"), arrLbl = I18n.t("Ułóż EQ");
            int bw = Math.max(Math.max(mc.textRenderer.getWidth(saveLbl), mc.textRenderer.getWidth(arrLbl)) + 14, 84);   // szerokość dopasowana do napisu
            btns.add(ButtonWidget.builder(Text.literal(saveLbl), b -> saveActive(mc)).dimensions(w - bw - 4, 4, bw, 18).build());
            btns.add(ButtonWidget.builder(Text.literal(arrLbl), b -> start(mc, hs)).dimensions(w - bw - 4, 24, bw, 18).build());
            if (Config.I.eqAuto && hs.getScreenHandler() instanceof GenericContainerScreenHandler) {
                String t = hs.getTitle().getString().toLowerCase(Locale.ROOT);
                for (String kw : Config.I.eqKeywords) if (!kw.isBlank() && t.contains(kw.toLowerCase(Locale.ROOT))) { autoScreen = hs; pendingAuto = 10; break; }
            }
            ScreenEvents.remove(scr).register(s -> { if (running && screen == s) stop(mc, I18n.t("Przerwano: zamknięto okno.")); });
        });
    }

    // ---------- helpery ----------
    private static boolean supported(ScreenHandler h) { return containerSize(h) > 0 || h instanceof PlayerScreenHandler; }
    private static int containerSize(ScreenHandler h) {
        if (h instanceof GenericContainerScreenHandler g) return g.getRows() * 9;
        if (h instanceof ShulkerBoxScreenHandler) return 27;
        return 0;
    }
    private static String idOf(ItemStack s) { return Registries.ITEM.getId(s.getItem()).toString(); }
    private static String nameOf(ItemStack s) { Text n = s.get(DataComponentTypes.CUSTOM_NAME); return n == null ? "" : n.getString(); }
    private static boolean matches(ItemStack s, Entry e) { return !s.isEmpty() && idOf(s).equals(e.id) && nameOf(s).equals(e.name); }
    private static void msg(MinecraftClient mc, String s) { if (mc.player != null) mc.player.sendMessage(Text.literal(s).formatted(Formatting.YELLOW), true); }

    // ---------- zapis ----------
    private static List<Entry> snapshot(MinecraftClient mc) {
        List<Entry> l = new ArrayList<>();
        for (int i = 0; i < 36; i++) {
            ItemStack s = mc.player.getInventory().getStack(i);
            if (s.isEmpty()) continue;
            Entry e = new Entry(); e.slot = i; e.id = idOf(s); e.name = nameOf(s); e.count = s.getCount();
            l.add(e);
        }
        return l;
    }
    public static void saveNew(MinecraftClient mc) {
        if (mc.player == null) return;
        String name = I18n.t("Układ ") + (Config.I.layouts.size() + 1);
        while (Config.I.layouts.containsKey(name)) name += "+";
        Config.I.layouts.put(name, snapshot(mc)); Config.I.eqActive = name; Config.dirty();
        msg(mc, I18n.t("Zapisano ekwipunek jako: ") + name);
    }
    public static void saveActive(MinecraftClient mc) {
        if (mc.player == null) return;
        if (Config.I.eqActive.isEmpty() || !Config.I.layouts.containsKey(Config.I.eqActive)) { saveNew(mc); return; }
        Config.I.layouts.put(Config.I.eqActive, snapshot(mc)); Config.dirty();
        msg(mc, I18n.t("Zaktualizowano układ: ") + Config.I.eqActive);
    }

    // ---------- układanie ----------
    public static void start(MinecraftClient mc, HandledScreen<?> hs) {
        if (running || mc.player == null) return;
        List<Entry> want = Config.I.layouts.get(Config.I.eqActive);
        if (want == null) { msg(mc, I18n.t("Brak zapisanego układu - najpierw kliknij 'Zapisz EQ'.")); return; }
        if (!hs.getScreenHandler().getCursorStack().isEmpty()) { msg(mc, I18n.t("Odłóż przedmiot z kursora i spróbuj ponownie.")); return; }
        ops.clear(); tried.clear(); missing.clear();
        screen = hs; running = true; clicks = 0; wait = 1;
        msg(mc, I18n.t("Układam ekwipunek: ") + Config.I.eqActive);
    }

    private static void stop(MinecraftClient mc, String m) { running = false; ops.clear(); if (m != null) msg(mc, m); }

    private static void tick(MinecraftClient mc) {
        if (pendingAuto > 0 && --pendingAuto == 0 && mc.currentScreen == autoScreen && autoScreen != null && Config.I.eqAuto) start(mc, autoScreen);
        if (!running) return;
        if (mc.player == null || mc.currentScreen != screen) { stop(mc, I18n.t("Przerwano: zamknięto okno.")); return; }
        if (--wait > 0) return;
        wait = Math.max(1, Config.I.eqDelay);
        if (ops.isEmpty() && !plan(mc)) {
            String m = missing.isEmpty() ? I18n.t("Ekwipunek ułożony.") : I18n.t("Ułożone. Brakuje: ") + String.join(", ", missing.subList(0, Math.min(3, missing.size()))) + (missing.size() > 3 ? "..." : "");
            stop(mc, m); return;
        }
        int[] op = ops.poll();
        if (op == null) return;
        ScreenHandler h = screen.getScreenHandler();
        if (op[1] == 1 && h.getCursorStack().isEmpty()) return;     // krok warunkowy: tylko gdy coś jest na kursorze
        mc.interactionManager.clickSlot(h.syncId, op[0], 0, SlotActionType.PICKUP, mc.player);
        if (++clicks > 200) stop(mc, I18n.t("Przerwano: limit operacji."));
    }

    /** Planuje kolejny ruch (2-3 kliknięcia) na podstawie aktualnego stanu okna. @return false, gdy nic już nie ma do zrobienia */
    private static boolean plan(MinecraftClient mc) {
        ScreenHandler h = screen.getScreenHandler();
        List<Entry> want = Config.I.layouts.get(Config.I.eqActive);
        if (want == null) return false;
        int[] pslot = new int[36]; Arrays.fill(pslot, -1);
        List<Integer> cslots = new ArrayList<>();
        int csize = containerSize(h);
        for (int i = 0; i < h.slots.size(); i++) {
            Slot s = h.slots.get(i);
            if (s.inventory == mc.player.getInventory()) { int idx = s.getIndex(); if (idx >= 0 && idx < 36) pslot[idx] = i; }
            else if (i < csize) cslots.add(i);
        }
        Map<Integer, Entry> desired = new TreeMap<>();
        for (Entry e : want) if (e.slot >= 0 && e.slot < 36 && pslot[e.slot] >= 0) desired.put(e.slot, e);
        Set<Integer> locked = new HashSet<>();
        for (var d : desired.entrySet()) if (matches(h.getSlot(pslot[d.getKey()]).getStack(), d.getValue())) locked.add(d.getKey());

        // 1) brakujące przedmioty: najpierw z ekwipunku (złe miejsce), potem ze skrzyni
        for (var d : desired.entrySet()) {
            int idx = d.getKey();
            if (locked.contains(idx) || tried.contains(idx)) continue;
            Entry e = d.getValue(); int src = -1;
            for (int p = 0; p < 36 && src < 0; p++)
                if (p != idx && pslot[p] >= 0 && !locked.contains(p) && matches(h.getSlot(pslot[p]).getStack(), e)) src = pslot[p];
            for (int i = 0; i < cslots.size() && src < 0; i++)
                if (matches(h.getSlot(cslots.get(i)).getStack(), e)) src = cslots.get(i);
            tried.add(idx);
            if (src < 0) { missing.add(e.name.isEmpty() ? e.id.replace("minecraft:", "") : e.name); continue; }
            ops.add(new int[]{src, 0}); ops.add(new int[]{pslot[idx], 0}); ops.add(new int[]{src, 1});   // podnieś, połóż/zamień, odłóż resztę
            return true;
        }
        // 2) uzupełnianie ilości ze skrzyni
        for (var d : desired.entrySet()) {
            int idx = d.getKey(); Entry e = d.getValue();
            if (e.count <= 1 || tried.contains(1000 + idx)) continue;
            ItemStack cur = h.getSlot(pslot[idx]).getStack();
            if (!matches(cur, e) || cur.getCount() >= Math.min(e.count, cur.getMaxCount())) continue;
            tried.add(1000 + idx);
            for (int cs : cslots) if (matches(h.getSlot(cs).getStack(), e)) {
                ops.add(new int[]{cs, 0}); ops.add(new int[]{pslot[idx], 0}); ops.add(new int[]{cs, 1});
                return true;
            }
        }
        return false;
    }
}
