package pl.qynq.client.gui;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.MathHelper;
import org.lwjgl.glfw.GLFW;
import pl.qynq.client.*;

import java.nio.file.Path;
import java.util.*;
import java.util.function.DoubleConsumer;

/** Menu klienta: zakładki HUD / MODS / SETTINGS, czarno-żółty motyw, animacja otwarcia. */
public class MenuScreen extends Screen {
    private static final int YEL = 0xFFFFD60A, PANEL = 0xFF141414, PANEL2 = 0xFF1E1E1E, LINE = 0xFF2C2C2C, TXT = 0xFFEDEDED, MUTED = 0xFF8C8C8C, RED = 0xFFFF5555, ORG = 0xFFFFAA00, GRN = 0xFF55DD66;
    private static final int[] SWATCH = {0xFFD60A, 0xFFFFFF, 0xFF4D4D, 0x4CD964, 0x33B5FF, 0xFF66CC, 0xFFA500, 0xA855F7};
    private static final int HEADER = 26;
    private static final String[] THEMES = {"Ciemny", "Żółty zmierzch", "Granat", "Fiolet", "Czerwień", "Zieleń", "Szary"};
    private static final int[] BG_TOP = {0x0B0B0B, 0x2E2400, 0x001838, 0x240D3D, 0x3A0C0C, 0x0B2A14, 0x303030};
    private static final int[] BG_BOT = {0x000000, 0x000000, 0x000000, 0x000000, 0x000000, 0x000000, 0x0C0C0C};
    private static final String[] ARMOR_TEXT = {"Wytrzymałość", "Procent", "Brak"};
    private enum Tab { HUD("HUD"), MODS("MODY"), SETTINGS("USTAWIENIA"), KEYS("KLAWISZE"); final String label; Tab(String l) { label = l; } }
    private static Tab last = Tab.HUD;
    private static String sel = "fps";

    private record Hit(int x, int y, int w, int h, int c1, int c2, Runnable click, DoubleConsumer drag) {
        boolean in(double mx, double my) { return mx >= x && mx < x + w && my >= Math.max(y, c1) && my < Math.min(y + h, c2); }
    }

    private final Screen parent;
    private Tab tab = last;
    private final long t0 = System.nanoTime();
    private long tabAt = t0;
    private final List<Hit> hits = new ArrayList<>();
    private Hit drag;
    private final float[] scroll = new float[4];
    private float contentH;
    private int mx, my, c1 = 0, c2 = 100000, lx, lw, ly, base, idx;
    private float fade = 1f;
    private int panelX, panelY, panelW, panelH;
    private String search = ""; private boolean searchFocus;
    private Hud.Element dragEl; private float ddx, ddy;
    private String confirm = ""; private long confirmAt;
    private String ssStats = "";
    private final float[] hsv = new float[3];
    private String hsvKey = "", hexText = "";
    private boolean hexFocus;
    private int editIdx = -1, captureIdx = -1;   // edytowana komenda / przypisywany klawisz (zakładka KLAWISZE)
    private java.util.function.IntConsumer hexSetter;

    public MenuScreen(Screen parent) { super(Text.literal("QYNQ Client")); this.parent = parent; }

    @Override protected void init() {
        Hud.editing = tab == Tab.HUD;
        ModManager.refresh();
        ssStats = Modules.screenshotStats();
    }
    @Override public void removed() { Hud.editing = false; Config.dirty(); Config.save(); }
    @Override public void close() { client.setScreen(parent); }
    @Override public boolean shouldPause() { return false; }
    @Override public void renderBackground(DrawContext c, int a, int b, float d) {}

    private void setTab(Tab t) { tab = t; last = t; tabAt = System.nanoTime(); searchFocus = false; editIdx = -1; captureIdx = -1; Hud.editing = t == Tab.HUD; }

    // ---------- pomocnicze rysowanie ----------
    private int a(int col) { int al = (int) ((col >>> 24) * fade); return (al << 24) | (col & 0xFFFFFF); }
    private void fill(DrawContext c, int x1, int y1, int x2, int y2, int col) { int v = a(col); if ((v >>> 24) > 0) c.fill(x1, y1, x2, y2, v); }
    private void border(DrawContext c, int x, int y, int w, int h, int col) { fill(c, x, y, x + w, y + 1, col); fill(c, x, y + h - 1, x + w, y + h, col); fill(c, x, y, x + 1, y + h, col); fill(c, x + w - 1, y, x + w, y + h, col); }
    private void text(DrawContext c, String s, int x, int y, int col) { s = I18n.t(s); int v = a(col); if ((v >>> 24) >= 8) c.drawText(textRenderer, s, x, y, v, false); }
    private String trim(String s, int w) { return textRenderer.getWidth(s) <= w ? s : textRenderer.trimToWidth(s, Math.max(0, w - 6)) + "..."; }
    private boolean over(int x, int y, int w, int h) { return mx >= x && mx < x + w && my >= Math.max(y, c1) && my < Math.min(y + h, c2); }
    private void hit(int x, int y, int w, int h, Runnable r, DoubleConsumer d) { if (y + h >= c1 && y <= c2) hits.add(new Hit(x, y, w, h, c1, c2, r, d)); }

    private void button(DrawContext c, int x, int y, int w, int h, String label, boolean primary, Runnable r) {
        label = I18n.t(label);
        boolean hov = over(x, y, w, h);
        fill(c, x, y, x + w, y + h, primary ? (hov ? 0xFFFFE655 : YEL) : (hov ? 0xFF2E2E2E : PANEL2));
        if (!primary) border(c, x, y, w, h, hov ? YEL : LINE);
        int tw = textRenderer.getWidth(label);
        if (tw > w - 6) {   // za długi napis: zmniejsz, żeby nie był ucinany ani nie wychodził poza przycisk
            float sc = Math.max(0.55f, (w - 6f) / tw);
            var ms = c.getMatrices();
            ms.push(); ms.translate(x + w / 2f, y + h / 2f, 0f); ms.scale(sc, sc, 1f);
            text(c, label, -tw / 2, -4, primary ? 0xFF000000 : TXT);
            ms.pop();
        } else text(c, label, x + (w - tw) / 2, y + (h - 8) / 2, primary ? 0xFF000000 : TXT);
        hit(x, y, w, h, r, null);
    }
    private void toggle(DrawContext c, int x, int y, boolean on, Runnable r) {
        fill(c, x, y, x + 26, y + 12, on ? YEL : 0xFF2A2A2A);
        fill(c, on ? x + 16 : x + 2, y + 2, on ? x + 24 : x + 10, y + 10, on ? 0xFF000000 : 0xFF777777);
        hit(x - 2, y - 2, 30, 16, r, null);
    }
    /** Tekst pomocniczy z zawijaniem do szerokości panelu (tłumaczenia bywają długie). */
    private void hint(DrawContext c, String s, int col) {
        StringBuilder line = new StringBuilder();
        for (String word : I18n.t(s).split(" ")) {
            String test = line.length() == 0 ? word : line + " " + word;
            if (textRenderer.getWidth(test) > lw && line.length() > 0) { text(c, line.toString(), lx, ly, col); ly += 10; line.setLength(0); line.append(word); }
            else { line.setLength(0); line.append(test); }
        }
        if (line.length() > 0) { text(c, line.toString(), lx, ly, col); ly += 10; }
        ly += 2;
    }
    private void label(DrawContext c, String s) { ly += 4; text(c, s, lx, ly, YEL); fill(c, lx, ly + 10, lx + lw, ly + 11, LINE); ly += 16; }
    private void stepper(DrawContext c, String name, String val, Runnable minus, Runnable plus) {
        name = I18n.t(name); val = I18n.t(val);
        text(c, trim(name, lw - 80), lx, ly + 4, MUTED);
        int bx = lx + lw - 70;
        button(c, bx, ly, 14, 14, "-", false, minus);
        text(c, val, bx + 14 + (42 - textRenderer.getWidth(val)) / 2, ly + 4, TXT);
        button(c, bx + 56, ly, 14, 14, "+", false, plus);
        ly += 18;
    }
    private void toggleRow(DrawContext c, String name, boolean v, Runnable r) { text(c, trim(name, lw - 36), lx, ly + 2, TXT); toggle(c, lx + lw - 28, ly, v, r); ly += 18; }
    private void swatches(DrawContext c, int cur, java.util.function.IntConsumer set) {
        for (int i = 0; i < SWATCH.length; i++) {
            int x = lx + i * 18, col = SWATCH[i];
            fill(c, x, ly, x + 14, ly + 14, 0xFF000000 | col);
            if ((cur & 0xFFFFFF) == col) border(c, x - 1, ly - 1, 16, 16, 0xFFFFFFFF);
            hit(x, ly, 14, 14, () -> { set.accept(col); Config.dirty(); }, null);
        }
        ly += 20;
    }

    private static int hsvRgb(float h, float sat, float v) { return MathHelper.hsvToRgb(Math.min(h, 0.999f), sat, v) & 0xFFFFFF; }
    private static void rgb2hsv(int rgb, float[] o) {
        float r = ((rgb >> 16) & 255) / 255f, g = ((rgb >> 8) & 255) / 255f, b = (rgb & 255) / 255f;
        float max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b)), d = max - min, h;
        if (d == 0) h = 0; else if (max == r) h = ((g - b) / d) % 6; else if (max == g) h = (b - r) / d + 2; else h = (r - g) / d + 4;
        h /= 6f; if (h < 0) h += 1f;
        o[0] = h; o[1] = max == 0 ? 0 : d / max; o[2] = max;
    }
    private void applyHex() {
        if (hexText.length() == 6 && hexSetter != null) { int v = Integer.parseInt(hexText, 16); hexSetter.accept(v); rgb2hsv(v, hsv); Config.dirty(); }
    }

    /** Pełny wybór koloru: gotowe kolory + suwaki odcień/nasycenie/jasność + pole HEX. */
    private void colorPicker(DrawContext c, String key, int cur, java.util.function.IntConsumer set) {
        if (!key.equals(hsvKey)) { hsvKey = key; rgb2hsv(cur, hsv); hexFocus = false; }
        hexSetter = set;
        swatches(c, cur, col -> { set.accept(col); rgb2hsv(col, hsv); });
        String[] names = {"Odcień", "Nasycenie", "Jasność"};
        int bx = lx + 62, bw = lw - 62 - 6;
        for (int kind = 0; kind < 3; kind++) {
            text(c, names[kind], lx, ly + 1, MUTED);
            for (int px = 0; px < bw; px += 3) {
                float t = px / (float) bw;
                int col = kind == 0 ? hsvRgb(t, 1f, 1f) : kind == 1 ? hsvRgb(hsv[0], t, hsv[2]) : hsvRgb(hsv[0], hsv[1], t);
                fill(c, bx + px, ly, bx + Math.min(px + 3, bw), ly + 10, 0xFF000000 | col);
            }
            int mk = bx + (int) (hsv[kind] * bw);
            fill(c, mk - 1, ly - 2, mk + 1, ly + 12, 0xFFFFFFFF);
            final int k2 = kind;
            hit(bx, ly - 2, bw, 14, null, d -> {
                hsv[k2] = MathHelper.clamp((float) ((d - bx) / bw), 0f, 1f);
                set.accept(hsvRgb(hsv[0], hsv[1], hsv[2])); Config.dirty();
            });
            ly += 16;
        }
        text(c, "HEX  #", lx, ly + 3, MUTED);
        int hx = lx + 40;
        if (!hexFocus) hexText = String.format("%06X", cur & 0xFFFFFF);
        fill(c, hx, ly, hx + 60, ly + 14, PANEL2);
        border(c, hx, ly, 60, 14, hexFocus ? YEL : LINE);
        text(c, hexText + (hexFocus && (System.currentTimeMillis() / 500) % 2 == 0 ? "_" : ""), hx + 4, ly + 3, TXT);
        fill(c, hx + 68, ly + 1, hx + 82, ly + 13, 0xFF000000 | (cur & 0xFFFFFF));
        hit(hx, ly, 60, 14, () -> { hexFocus = true; hexText = ""; }, null);
        ly += 20;
    }

    private void beginScroll(DrawContext c, int x, int y, int w, int h, int i) {
        idx = i;
        scroll[i] = MathHelper.clamp(scroll[i], 0, Math.max(0, contentH - h));
        c.enableScissor(x - 2, y, x + w + 2, y + h);
        c1 = y; c2 = y + h; lx = x; lw = w; base = y - (int) scroll[i]; ly = base;
    }
    private void endScroll(DrawContext c) {
        c.disableScissor();
        contentH = ly - base;
        int h = c2 - c1;
        if (contentH > h) { int bh = Math.max(12, (int) (h * (h / contentH))); int by = c1 + (int) ((h - bh) * (scroll[idx] / (contentH - h))); fill(c, lx + lw + 2, by, lx + lw + 4, by + bh, YEL); }
        c1 = 0; c2 = 100000;
    }

    // ---------- render ----------
    @Override public void render(DrawContext c, int mouseX, int mouseY, float delta) {
        mx = mouseX; my = mouseY; hits.clear();
        long now = System.nanoTime();
        float open = Math.min(1f, (now - t0) / 220e6f); open = 1 - (1 - open) * (1 - open) * (1 - open);
        fade = open;
        boolean hud = tab == Tab.HUD;
        panelH = hud ? height - 10 : Math.min(height - 20, 300);
        panelW = hud ? Math.min(300, width - 10) : Math.min(440, width - 20);
        panelX = hud ? width - panelW - 5 : (width - panelW) / 2;
        panelY = (height - panelH) / 2 + (int) ((1 - open) * 14);
        if (!hud) backdrop(c);
        else { fill(c, width / 2, 0, width / 2 + 1, height, 0x22FFD60A); fill(c, 0, height / 2, width, height / 2 + 1, 0x22FFD60A); }
        for (Hud.Element e : Hud.ALL) if (e.sw > 0 && hud) border(c, (int) e.sx - 1, (int) e.sy - 1, (int) e.sw + 2, (int) e.sh + 2, e.id.equals(sel) ? YEL : 0x66FFFFFF);

        fill(c, panelX - 1, panelY - 1, panelX + panelW + 1, panelY + panelH + 1, LINE);
        fill(c, panelX, panelY, panelX + panelW, panelY + panelH, PANEL);
        // nagłówek
        fill(c, panelX, panelY, panelX + panelW, panelY + HEADER, 0xFF0B0B0B);
        fill(c, panelX, panelY + HEADER - 1, panelX + panelW, panelY + HEADER, YEL);
        fill(c, panelX + 6, panelY + 5, panelX + 22, panelY + 21, YEL);
        text(c, "QY", panelX + 9, panelY + 9, 0xFF000000);
        int v = a(YEL); if ((v >>> 24) >= 8) c.drawText(textRenderer, Text.literal("QYNQ").formatted(Formatting.BOLD), panelX + 27, panelY + 4, v, false);
        text(c, "CLIENT", panelX + 27, panelY + 14, MUTED);
        int tx = panelX + (hud ? 92 : 100);
        for (Tab t : Tab.values()) {
            int tw = textRenderer.getWidth(I18n.t(t.label)) + 14;
            boolean act = t == tab, hov = over(tx, panelY, tw, HEADER);
            if (hov && !act) fill(c, tx, panelY, tx + tw, panelY + HEADER - 1, 0xFF1A1A1A);
            text(c, I18n.t(t.label), tx + 7, panelY + 9, act ? YEL : (hov ? TXT : MUTED));
            if (act) fill(c, tx, panelY + HEADER - 3, tx + tw, panelY + HEADER - 1, YEL);
            hit(tx, panelY, tw, HEADER, () -> setTab(t), null);
            tx += tw;
        }
        // zawartość z animacją przełączania zakładki
        float tt = Math.min(1f, (now - tabAt) / 160e6f); fade = open * tt;
        int ix = panelX + 8, iy = panelY + HEADER + 6, iw = panelW - 18, ih = panelH - HEADER - 12;
        switch (tab) { case HUD -> hudTab(c, ix, iy, iw, ih); case MODS -> modsTab(c, ix, iy, iw, ih); case SETTINGS -> settingsTab(c, ix, iy, iw, ih); case KEYS -> keysTab(c, ix, iy, iw, ih); }
    }

    /** Tło menu: gradient wybranego motywu; w menu głównym (brak świata) w pełni kryjące. */
    private void backdrop(DrawContext c) {
        int t = Math.floorMod(Config.I.menuTheme, THEMES.length);
        int al = client.world == null ? 255 : (int) (255 * Config.I.menuDim / 100f);
        c.fillGradient(0, 0, width, height, a((al << 24) | BG_TOP[t]), a((al << 24) | BG_BOT[t]));
    }

    // ---------- HUD ----------
    private void hudTab(DrawContext c, int x, int y, int w, int h) {
        beginScroll(c, x, y, w, h, 0);
        if (client.world == null) { hint(c, "Wejdź do świata, by przeciągać elementy.", ORG); }
        else { hint(c, "Przeciągaj elementy myszą, kółko = rozmiar", MUTED); }
        label(c, "ELEMENTY");
        for (Hud.Element e : Hud.ALL) {
            boolean s = e.id.equals(sel);
            fill(c, lx, ly, lx + lw, ly + 16, s ? 0xFF2A2500 : PANEL2);
            if (s) fill(c, lx, ly, lx + 2, ly + 16, YEL);
            text(c, e.title, lx + 6, ly + 4, TXT);
            hit(lx, ly, lw, 16, () -> sel = e.id, null);
            toggle(c, lx + lw - 30, ly + 2, e.cfg().enabled, () -> { e.cfg().enabled = !e.cfg().enabled; Config.dirty(); });
            ly += 18;
        }
        Hud.Element se = null;
        for (Hud.Element e : Hud.ALL) if (e.id.equals(sel)) se = e;
        if (se != null) {
            final Hud.Element el = se; Config.El cf = el.cfg();
            label(c, I18n.t("USTAWIENIA: ") + el.title.toUpperCase());
            stepper(c, "Rozmiar", String.format(Locale.ROOT, "%.2f", cf.scale), () -> { cf.scale = Math.max(.5f, cf.scale - .05f); Config.dirty(); }, () -> { cf.scale = Math.min(3f, cf.scale + .05f); Config.dirty(); });
            stepper(c, "Przezroczystość", (int) (cf.opacity * 100) + "%", () -> { cf.opacity = Math.max(.1f, cf.opacity - .05f); Config.dirty(); }, () -> { cf.opacity = Math.min(1f, cf.opacity + .05f); Config.dirty(); });
            toggleRow(c, "Tło", cf.bg, () -> { cf.bg = !cf.bg; Config.dirty(); });
            hint(c, "Kolor", MUTED);
            colorPicker(c, "hud:" + el.id, cf.color, col -> cf.color = col);
            button(c, lx, ly, lw, 16, "Zastosuj ten kolor do wszystkich elementów", false, () -> { for (Hud.Element e2 : Hud.ALL) e2.cfg().color = cf.color; Config.dirty(); });
            ly += 22;
            button(c, lx, ly, lw / 2 - 2, 16, "Reset pozycji", false, () -> { Config.El d = el.cfg(); d.x = 0.05f; d.y = 0.05f; Config.dirty(); });
            button(c, lx + lw / 2 + 2, ly, lw / 2 - 2, 16, "Reset elementu", false, el::reset);
            ly += 22;
        }
        label(c, "PROFILE HUD");
        button(c, lx, ly, lw, 16, "Zapisz bieżący układ jako nowy profil", true, () -> Hud.saveProfile(I18n.t("Profil ") + (Config.I.profiles.size() + 1)));
        ly += 20;
        for (String name : new ArrayList<>(Config.I.profiles.keySet())) {
            fill(c, lx, ly, lx + lw, ly + 16, PANEL2);
            text(c, name, lx + 5, ly + 4, TXT);
            button(c, lx + lw - 74, ly + 1, 48, 14, "Wczytaj", false, () -> Hud.loadProfile(name));
            button(c, lx + lw - 22, ly + 1, 20, 14, "X", false, () -> { Config.I.profiles.remove(name); Config.dirty(); });
            ly += 18;
        }
        ly += 6;
        endScroll(c);
    }

    // ---------- MODS ----------
    private void modsTab(DrawContext c, int x, int y, int w, int h) {
        // pole wyszukiwarki
        int sw = w - 124;
        fill(c, x, y, x + sw, y + 16, PANEL2);
        border(c, x, y, sw, 16, searchFocus ? YEL : LINE);
        boolean blink = (System.currentTimeMillis() / 500) % 2 == 0;
        String shown = search.isEmpty() && !searchFocus ? "Szukaj modów..." : trim(search, sw - 14) + (searchFocus && blink ? "_" : "");
        text(c, shown, x + 5, y + 4, search.isEmpty() && !searchFocus ? MUTED : TXT);
        hit(x, y, sw, 16, () -> searchFocus = true, null);
        button(c, x + sw + 4, y, 56, 16, "Odśwież", false, ModManager::refresh);
        button(c, x + sw + 64, y, 56, 16, "Folder", false, () -> OsUtil.openFolder(ModManager.dir()));
        text(c, "Aby zainstalować mod: przeciągnij plik .jar na okno gry.", x, y + 21, MUTED);

        int top = y + 32, bottom = y + h - 34;
        beginScroll(c, x, top, w, bottom - top, 1);
        String q = search.toLowerCase(Locale.ROOT);
        label(c, "WBUDOWANE (przełączane od razu)");
        for (Modules.Def d : Modules.ALL) {
            if (!q.isEmpty() && !(d.name().toLowerCase(Locale.ROOT).contains(q) || d.desc().toLowerCase(Locale.ROOT).contains(q) || d.id().contains(q))) continue;
            boolean on = Modules.on(d.id());
            row(c, d.name(), "v" + modVersion(), d.desc(), null, on, () -> Modules.set(d.id(), !on), null, on ? YEL : 0xFF555555);
        }
        label(c, I18n.t("ZEWNĘTRZNE MODY (folder mods, zmiany po restarcie)") + (ModManager.scanning ? I18n.t(" - skanowanie...") : ""));
        for (ModManager.Ext m : ModManager.mods) {
            if (!q.isEmpty() && !(m.name.toLowerCase(Locale.ROOT).contains(q) || m.id.toLowerCase(Locale.ROOT).contains(q) || m.desc.toLowerCase(Locale.ROOT).contains(q))) continue;
            boolean err = m.issues.stream().anyMatch(ModManager.Issue::error);
            String tag = m.self ? I18n.t(" [ten klient]") : (m.enabled ? (m.loaded ? "" : I18n.t(" [nowy]")) : I18n.t(" [wyłączony]"));
            List<String> extra = new ArrayList<>();
            if (!m.depends.isEmpty()) { List<String> ids = new ArrayList<>(m.depends.keySet()); ids.removeAll(List.of("minecraft", "fabricloader", "java")); if (!ids.isEmpty()) extra.add(I18n.t("Zależności: ") + String.join(", ", ids)); }
            String delLabel = confirm.equals(m.file()) && System.currentTimeMillis() - confirmAt < 3000 ? "Na pewno?" : "Usuń";
            row(c, m.name + tag, m.version.isEmpty() ? "" : "v" + m.version, m.desc.isEmpty() ? m.file() : m.desc, extra.isEmpty() ? null : extra.get(0),
                    m.enabled, m.self || m.error != null ? null : () -> ModManager.setEnabled(m, !m.enabled),
                    m.self ? null : () -> {
                        if (delLabel.equals("Na pewno?")) { ModManager.delete(m); confirm = ""; } else { confirm = m.file(); confirmAt = System.currentTimeMillis(); }
                    },
                    err ? 0xFFFF4444 : (m.enabled ? YEL : 0xFF555555), m.issues, delLabel);
        }
        ly += 4;
        endScroll(c);

        // komunikaty
        int my0 = y + h - 30;
        if (ModManager.restartRequired) text(c, "Wymagany restart gry, aby zastosować zmiany w modach.", x, my0, YEL);
        List<String> log; synchronized (ModManager.LOG) { log = new ArrayList<>(ModManager.LOG); }
        for (int i = Math.max(0, log.size() - 2), k = 0; i < log.size(); i++, k++) {
            String lm = log.get(i); boolean le = lm.startsWith("!");
            text(c, trim(le ? lm.substring(1) : lm, w), x, my0 + 10 + k * 10, le ? RED : MUTED);
        }
    }

    private static String modVersion() { return net.fabricmc.loader.api.FabricLoader.getInstance().getModContainer(QynqClient.ID).map(m -> m.getMetadata().getVersion().getFriendlyString()).orElse("dev"); }

    private void row(DrawContext c, String name, String ver, String desc, String extra, boolean on, Runnable tgl, Runnable del, int stripe) { row(c, name, ver, desc, extra, on, tgl, del, stripe, null, "Usuń"); }

    private void row(DrawContext c, String name, String ver, String desc, String extra, boolean on, Runnable tgl, Runnable del, int stripe, List<ModManager.Issue> issues, String delLabel) {
        name = I18n.t(name); desc = I18n.t(desc);
        int n = issues == null ? 0 : issues.size();
        int h = 26 + (extra != null ? 10 : 0) + n * 10;
        if (ly + h >= c1 && ly <= c2) {
            fill(c, lx, ly, lx + lw, ly + h, PANEL2); fill(c, lx, ly, lx + 2, ly + h, stripe);
            int right = lx + lw - 8 - (tgl != null ? 30 : 0) - (del != null ? 46 : 0);
            int aw = right - lx - 8;
            text(c, trim(name, aw - textRenderer.getWidth(ver) - 6), lx + 6, ly + 4, TXT);
            text(c, ver, lx + 6 + Math.min(textRenderer.getWidth(trim(name, aw - textRenderer.getWidth(ver) - 6)) + 5, aw), ly + 4, MUTED);
            text(c, trim(desc, aw), lx + 6, ly + 14, MUTED);
            int yy = ly + 24;
            if (extra != null) { text(c, trim(extra, lw - 12), lx + 6, yy, 0xFF6F6F6F); yy += 10; }
            if (issues != null) for (ModManager.Issue is : issues) { text(c, trim((is.error() ? "[X] " : "[!] ") + is.text(), lw - 12), lx + 6, yy, is.error() ? RED : ORG); yy += 10; }
            int rx = lx + lw - 8;
            if (tgl != null) { rx -= 26; toggle(c, rx, ly + 7, on, tgl); rx -= 8; }
            if (del != null) { button(c, rx - 40, ly + 5, 40, 14, delLabel, false, del); }
        }
        ly += h + 3;
    }

    // ---------- KLAWISZE (komendy pod klawiszami) ----------
    private void keysTab(DrawContext c, int x, int y, int w, int h) {
        beginScroll(c, x, y, w, h, 3);
        List<KeyCommands.Bind> l = Config.I.keyCmds;
        hint(c, "Przypisz klawisz do komendy (np. /spawn) lub wiadomości na czacie. Klawisz działa w grze, gdy nie masz otwartego okna.", MUTED);
        hint(c, "Przy przypisywaniu: Esc anuluje, Backspace usuwa klawisz. W polu komendy Enter zatwierdza.", MUTED);
        button(c, lx, ly, lw, 16, "Dodaj komendę", true, () -> { l.add(new KeyCommands.Bind()); editIdx = l.size() - 1; captureIdx = -1; Config.dirty(); });
        ly += 24;
        boolean blink = (System.currentTimeMillis() / 500) % 2 == 0;
        for (int i = 0; i < l.size(); i++) {
            final int idx = i;
            KeyCommands.Bind b = l.get(i);
            fill(c, lx, ly, lx + lw, ly + 22, PANEL2);
            fill(c, lx, ly, lx + 2, ly + 22, b.enabled ? YEL : 0xFF555555);
            toggle(c, lx + 6, ly + 5, b.enabled, () -> { b.enabled = !b.enabled; Config.dirty(); });
            boolean cap = captureIdx == idx;
            String kl = cap ? "Naciśnij klawisz..." : (b.key < 0 ? "Przypisz klawisz" : KeyCommands.keyName(b.key));
            button(c, lx + 38, ly + 3, 100, 16, kl, cap, () -> { captureIdx = idx; editIdx = -1; });
            int fx = lx + 144, fw = lw - 144 - 50;
            boolean ed = editIdx == idx;
            fill(c, fx, ly + 3, fx + fw, ly + 19, 0xFF0E0E0E);
            border(c, fx, ly + 3, fw, 16, ed ? YEL : LINE);
            boolean empty = b.command.isEmpty() && !ed;
            String shown = empty ? I18n.t("/komenda lub wiadomość") : b.command + (ed && blink ? "_" : "");
            if (textRenderer.getWidth(shown) > fw - 10) shown = textRenderer.trimToWidth(shown, fw - 10, true);   // pokaż koniec wpisywanego tekstu
            text(c, shown, fx + 4, ly + 7, empty ? MUTED : TXT);
            hit(fx, ly + 3, fw, 16, () -> { editIdx = idx; captureIdx = -1; }, null);
            button(c, lx + lw - 46, ly + 3, 42, 16, "Usuń", false, () -> { l.remove(idx); editIdx = -1; captureIdx = -1; Config.dirty(); });
            ly += 24;
            String cf = KeyCommands.conflict(client, l, idx);
            if (cf != null) { text(c, trim(cf, lw - 10), lx + 6, ly, ORG); ly += 11; }
        }
        ly += 6;
        endScroll(c);
    }

    // ---------- SETTINGS ----------
    private void settingsTab(DrawContext c, int x, int y, int w, int h) {
        beginScroll(c, x, y, w, h, 2);
        Config k = Config.I;
        label(c, "JĘZYK / LANGUAGE");
        int per = 4, bw = (lw - (per - 1) * 4) / per;
        for (int li = 0; li < I18n.CODES.length; li++) {
            final String code = I18n.CODES[li];
            button(c, lx + (li % per) * (bw + 4), ly + (li / per) * 20, bw, 16, I18n.NAMES[li], code.equals(k.lang), () -> { k.lang = code; Config.dirty(); });
        }
        ly += 44;
        label(c, "LOW FIRE (niski ogień)");
        stepper(c, "Obniżenie ognia", k.lowFire + "%", () -> { k.lowFire = Math.max(0, k.lowFire - 5); Config.dirty(); }, () -> { k.lowFire = Math.min(80, k.lowFire + 5); Config.dirty(); });
        hint(c, "Obniża ogień na ekranie, żeby mniej zasłaniał widok. Włącz moduł Low Fire w MODS.", MUTED);
        label(c, "WYDAJNOŚĆ");
        stepper(c, "Preset grafiki", Performance.PRESETS[Math.floorMod(k.perfPreset, 3)], () -> { k.perfPreset = (k.perfPreset + 2) % 3; Config.dirty(); }, () -> { k.perfPreset = (k.perfPreset + 1) % 3; Config.dirty(); });
        button(c, lx, ly, lw, 16, "Zastosuj preset", true, () -> Performance.apply(client, k.perfPreset));
        ly += 20;
        button(c, lx, ly, lw, 16, "Przywróć poprzednie ustawienia", false, () -> Performance.restore(client));
        ly += 22;
        toggleRow(c, "Ogranicz FPS, gdy okno jest w tle", k.perfBgLimit, () -> { k.perfBgLimit = !k.perfBgLimit; Config.dirty(); });
        hint(c, "Preset zmienia zasięg renderowania, cząsteczki, chmury i cienie. Poprzednie ustawienia są zapisywane.", MUTED);
        if (!Performance.status.isEmpty()) hint(c, Performance.status, YEL);
        hint(c, "Zalecane mody wydajnościowe (przeciągnij .jar na okno w MODS):", MUTED);
        String[][] perfMods = {{"sodium", "Sodium"}, {"lithium", "Lithium"}, {"ferritecore", "FerriteCore"}, {"immediatelyfast", "ImmediatelyFast"}, {"entityculling", "Entity Culling"}, {"modernfix", "ModernFix"}};
        for (String[] pm : perfMods) {
            boolean has = net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded(pm[0]);
            text(c, pm[1] + " - " + I18n.t(has ? "wykryty" : "brak"), lx + 6, ly, has ? GRN : ORG);
            ly += 11;
        }
        ly += 4;
        label(c, "EKWIPUNEK (zapisane układy)");
        toggleRow(c, "Auto-układanie po otwarciu enderchestu", k.eqAuto, () -> { k.eqAuto = !k.eqAuto; Config.dirty(); });
        stepper(c, "Opóźnienie kliknięć", k.eqDelay + " tick", () -> { k.eqDelay = Math.max(1, k.eqDelay - 1); Config.dirty(); }, () -> { k.eqDelay = Math.min(10, k.eqDelay + 1); Config.dirty(); });
        button(c, lx, ly, lw, 16, "Zapisz bieżący ekwipunek jako nowy układ", true, () -> InventoryLayout.saveNew(client));
        ly += 20;
        for (String ln : new ArrayList<>(k.layouts.keySet())) {
            boolean act = ln.equals(k.eqActive);
            fill(c, lx, ly, lx + lw, ly + 16, PANEL2);
            if (act) fill(c, lx, ly, lx + 2, ly + 16, YEL);
            text(c, ln + " (" + k.layouts.get(ln).size() + I18n.t(" przedm.)"), lx + 6, ly + 4, act ? YEL : TXT);
            button(c, lx + lw - 88, ly + 1, 62, 14, act ? "Aktywny" : "Wybierz", false, () -> { k.eqActive = ln; Config.dirty(); });
            button(c, lx + lw - 22, ly + 1, 20, 14, "X", false, () -> { k.layouts.remove(ln); if (ln.equals(k.eqActive)) k.eqActive = ""; Config.dirty(); });
            ly += 18;
        }
        hint(c, "W ekwipunku i skrzyni są przyciski 'Zapisz EQ' / 'Ułóż EQ' (prawy górny róg).", MUTED);
        hint(c, "Serwer może uznać szybkie klikanie za makro - zwiększ opóźnienie, jeśli blokuje.", MUTED);
        label(c, "KOMPATYBILNOŚĆ");
        boolean sodium = net.fabricmc.loader.api.FabricLoader.getInstance().isModLoaded("sodium");
        text(c, "Sodium: " + I18n.t(sodium ? "wykryty - działa razem z klientem" : "nie wykryty (zalecany; wrzuć jego .jar na okno gry w MODS)"), lx, ly, sodium ? GRN : ORG); ly += 12;
        label(c, "TŁO MENU");
        stepper(c, "Motyw", THEMES[Math.floorMod(k.menuTheme, THEMES.length)], () -> { k.menuTheme = Math.floorMod(k.menuTheme - 1, THEMES.length); Config.dirty(); }, () -> { k.menuTheme = Math.floorMod(k.menuTheme + 1, THEMES.length); Config.dirty(); });
        stepper(c, "Przyciemnienie", k.menuDim + "%", () -> { k.menuDim = Math.max(0, k.menuDim - 10); Config.dirty(); }, () -> { k.menuDim = Math.min(100, k.menuDim + 10); Config.dirty(); });
        hint(c, "W świecie tło jest półprzezroczyste; w menu głównym pełne.", MUTED);
        label(c, "FREELOOK");
        toggleRow(c, "Tryb przełączany (zamiast przytrzymania)", k.freelookToggle, () -> { k.freelookToggle = !k.freelookToggle; Config.dirty(); });
        toggleRow(c, "Widok z 3. osoby podczas freelook", k.freelookThirdPerson, () -> { k.freelookThirdPerson = !k.freelookThirdPerson; Config.dirty(); });
        hint(c, "Klawisz: Left Alt (zmiana w Sterowaniu). Włącz moduł w MODS.", MUTED);
        label(c, "ARMOR HUD");
        stepper(c, "Układ", k.armorHorizontal ? "Poziomy" : "Pionowy", () -> { k.armorHorizontal = !k.armorHorizontal; Config.dirty(); }, () -> { k.armorHorizontal = !k.armorHorizontal; Config.dirty(); });
        stepper(c, "Tekst", ARMOR_TEXT[k.armorText % 3], () -> { k.armorText = (k.armorText + 2) % 3; Config.dirty(); }, () -> { k.armorText = (k.armorText + 1) % 3; Config.dirty(); });
        toggleRow(c, "Pokaż przedmiot z ręki", k.armorHand, () -> { k.armorHand = !k.armorHand; Config.dirty(); });
        label(c, "ARMOR WARNING (ostrzeżenie na środku ekranu)");
        stepper(c, "Próg ostrzeżenia", k.warnPercent + "%", () -> { k.warnPercent = Math.max(5, k.warnPercent - 5); Config.dirty(); }, () -> { k.warnPercent = Math.min(50, k.warnPercent + 5); Config.dirty(); });
        stepper(c, "Czas wyświetlania", k.warnSeconds + "s", () -> { k.warnSeconds = Math.max(2, k.warnSeconds - 1); Config.dirty(); }, () -> { k.warnSeconds = Math.min(15, k.warnSeconds + 1); Config.dirty(); });
        toggleRow(c, "Powtarzaj co 30 s, gdy nadal niski", k.warnRepeat, () -> { k.warnRepeat = !k.warnRepeat; Config.dirty(); });
        button(c, lx, ly, lw, 16, "Pokaż testowe ostrzeżenie (zamknij menu, by zobaczyć)", false, Modules::testWarning);
        ly += 22;
        label(c, "ITEM ANIMATION (rozmiar i zamach przedmiotów)");
        String[] targets = {"Tylko miecze", "Miecze i narzędzia", "Wszystkie przedmioty"};
        stepper(c, "Zastosuj do", targets[k.animTarget % 3], () -> { k.animTarget = (k.animTarget + 2) % 3; Config.dirty(); }, () -> { k.animTarget = (k.animTarget + 1) % 3; Config.dirty(); });
        stepper(c, "Rozmiar przedmiotu", k.swordScale + "%", () -> { k.swordScale = Math.max(20, k.swordScale - 5); Config.dirty(); }, () -> { k.swordScale = Math.min(120, k.swordScale + 5); Config.dirty(); });
        stepper(c, "Pozycja w poziomie", "" + k.swordX, () -> { k.swordX = Math.max(-80, k.swordX - 4); Config.dirty(); }, () -> { k.swordX = Math.min(40, k.swordX + 4); Config.dirty(); });
        stepper(c, "Pozycja w pionie", "" + k.swordY, () -> { k.swordY = Math.max(-40, k.swordY - 4); Config.dirty(); }, () -> { k.swordY = Math.min(80, k.swordY + 4); Config.dirty(); });
        stepper(c, "Opuszczanie przy ataku", k.swordDip + "%", () -> { k.swordDip = Math.max(0, k.swordDip - 10); Config.dirty(); }, () -> { k.swordDip = Math.min(100, k.swordDip + 10); Config.dirty(); });
        stepper(c, "Pochylenie w spoczynku", k.swordIdle + "°", () -> { k.swordIdle = Math.max(-60, k.swordIdle - 5); Config.dirty(); }, () -> { k.swordIdle = Math.min(90, k.swordIdle + 5); Config.dirty(); });
        stepper(c, "Kąt zamachu", k.swordAngle + "°", () -> { k.swordAngle = Math.max(30, k.swordAngle - 5); Config.dirty(); }, () -> { k.swordAngle = Math.min(200, k.swordAngle + 5); Config.dirty(); });
        button(c, lx, ly, lw, 16, "Przywróć domyślne ustawienia animacji", false, () -> { k.swordIdle = 35; k.swordAngle = 125; k.swordScale = 60; k.swordX = -28; k.swordY = 20; k.swordDip = 20; Config.dirty(); });
        ly += 20;
        toggleRow(c, "Zastąp domyślny zamach", k.swordNoVanilla, () -> { k.swordNoVanilla = !k.swordNoVanilla; Config.dirty(); });
        hint(c, "Działa w pierwszej osobie w głównej ręce; nie dotyczy map, kuszy i używania przedmiotów (jedzenie, łuk, tarcza).", MUTED);
        label(c, "ZOOM");
        stepper(c, "Przybliżenie", String.format(Locale.ROOT, "%.1fx", k.zoomFactor), () -> { k.zoomFactor = Math.max(1.5f, k.zoomFactor - .5f); Config.dirty(); }, () -> { k.zoomFactor = Math.min(12f, k.zoomFactor + .5f); Config.dirty(); });
        toggleRow(c, "Płynny zoom", k.zoomSmooth, () -> { k.zoomSmooth = !k.zoomSmooth; Config.dirty(); });
        label(c, "CUSTOM CROSSHAIR");
        String[] st = {"Krzyż", "Kropka", "Koło", "Kwadrat"};
        stepper(c, "Styl", st[k.crossStyle % 4], () -> { k.crossStyle = (k.crossStyle + 3) % 4; Config.dirty(); }, () -> { k.crossStyle = (k.crossStyle + 1) % 4; Config.dirty(); });
        stepper(c, "Rozmiar", "" + k.crossSize, () -> { k.crossSize = Math.max(1, k.crossSize - 1); Config.dirty(); }, () -> { k.crossSize = Math.min(20, k.crossSize + 1); Config.dirty(); });
        stepper(c, "Przerwa", "" + k.crossGap, () -> { k.crossGap = Math.max(0, k.crossGap - 1); Config.dirty(); }, () -> { k.crossGap = Math.min(12, k.crossGap + 1); Config.dirty(); });
        stepper(c, "Grubość", "" + k.crossThickness, () -> { k.crossThickness = Math.max(1, k.crossThickness - 1); Config.dirty(); }, () -> { k.crossThickness = Math.min(6, k.crossThickness + 1); Config.dirty(); });
        hint(c, "Kolor", MUTED);
        colorPicker(c, "cross", k.crossColor, col -> k.crossColor = col);
        hint(c, "Włącz moduł 'Custom Crosshair' w zakładce MODS.", MUTED);
        label(c, "AUTO GG");
        String[] msgs = {"gg", "GG", "gg wp", "good game", "/gg"};
        int mi = Math.max(0, Arrays.asList(msgs).indexOf(k.ggMessage));
        stepper(c, "Wiadomość", k.ggMessage, () -> { k.ggMessage = msgs[(mi + msgs.length - 1) % msgs.length]; Config.dirty(); }, () -> { k.ggMessage = msgs[(mi + 1) % msgs.length]; Config.dirty(); });
        stepper(c, "Opóźnienie", String.format(Locale.ROOT, "%.1fs", k.ggDelayTicks / 20f), () -> { k.ggDelayTicks = Math.max(0, k.ggDelayTicks - 10); Config.dirty(); }, () -> { k.ggDelayTicks = Math.min(100, k.ggDelayTicks + 10); Config.dirty(); });
        hint(c, "Wzorce wykrywania: pole ggPatterns w qynqclient.json", MUTED);
        label(c, "SCREENSHOT MANAGER");
        text(c, ssStats, lx, ly, TXT); ly += 12;
        button(c, lx, ly, lw / 2 - 2, 16, "Otwórz folder", false, () -> OsUtil.openFolder(Modules.screenshotDir()));
        button(c, lx + lw / 2 + 2, ly, lw / 2 - 2, 16, "Odśwież statystyki", false, () -> ssStats = Modules.screenshotStats());
        ly += 22;
        hint(c, "Klawisze zmienisz w Opcje > Sterowanie > QYNQ Client.", MUTED);
        button(c, lx, ly, lw, 16, "Otwórz folder konfiguracji", false, () -> OsUtil.openFolder(net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir()));
        ly += 24;
        endScroll(c);
    }

    // ---------- wejście ----------
    @Override public boolean mouseClicked(double x, double y, int button) {
        if (button != 0) return super.mouseClicked(x, y, button);
        searchFocus = false; hexFocus = false; editIdx = -1; captureIdx = -1;
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (h.in(x, y)) { if (h.drag != null) { drag = h; h.drag.accept(x); } if (h.click != null) h.click.run(); return true; }
        }
        boolean inPanel = x >= panelX && x < panelX + panelW && y >= panelY && y < panelY + panelH;
        if (tab == Tab.HUD && !inPanel) {
            for (int i = Hud.ALL.size() - 1; i >= 0; i--) {
                Hud.Element e = Hud.ALL.get(i);
                if (e.sw > 0 && x >= e.sx && x < e.sx + e.sw && y >= e.sy && y < e.sy + e.sh) { sel = e.id; dragEl = e; ddx = (float) (x - e.sx); ddy = (float) (y - e.sy); return true; }
            }
        }
        return true;
    }
    @Override public boolean mouseDragged(double x, double y, int b, double dx, double dy) {
        if (dragEl != null) {
            float px = (float) x - ddx, py = (float) y - ddy;
            if (Math.abs(px + dragEl.sw / 2 - width / 2f) < 4) px = width / 2f - dragEl.sw / 2;   // przyciąganie do środka
            Config.El e = dragEl.cfg(); e.x = MathHelper.clamp(px / width, 0f, 1f); e.y = MathHelper.clamp(py / height, 0f, 1f); Config.dirty();
            return true;
        }
        return super.mouseDragged(x, y, b, dx, dy);
    }
    @Override public boolean mouseReleased(double x, double y, int b) { drag = null; dragEl = null; return super.mouseReleased(x, y, b); }
    @Override public boolean mouseScrolled(double x, double y, double h, double v) {
        if (tab == Tab.HUD) for (Hud.Element e : Hud.ALL)
            if (e.sw > 0 && x >= e.sx && x < e.sx + e.sw && y >= e.sy && y < e.sy + e.sh) { Config.El c = e.cfg(); c.scale = MathHelper.clamp(c.scale + (float) Math.signum(v) * .05f, .5f, 3f); Config.dirty(); return true; }
        scroll[tab.ordinal()] -= (float) v * 14; return true;
    }
    @Override public boolean charTyped(char ch, int mods) {
        if (editIdx >= 0 && editIdx < Config.I.keyCmds.size()) {
            KeyCommands.Bind eb = Config.I.keyCmds.get(editIdx);
            if (ch >= 32 && eb.command.length() < 100) { eb.command += ch; Config.dirty(); }
            return true;
        }
        if (hexFocus) {
            if (Character.digit(ch, 16) >= 0 && hexText.length() < 6) { hexText += Character.toUpperCase(ch); applyHex(); }
            return true;
        }
        if (searchFocus && ch >= 32 && search.length() < 40) { search += ch; return true; }
        return super.charTyped(ch, mods);
    }
    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (captureIdx >= 0) {   // przypisywanie klawisza do komendy
            if (captureIdx < Config.I.keyCmds.size()) {
                KeyCommands.Bind cb = Config.I.keyCmds.get(captureIdx);
                if (key == GLFW.GLFW_KEY_BACKSPACE || key == GLFW.GLFW_KEY_DELETE) { cb.key = -1; Config.dirty(); }
                else if (key != GLFW.GLFW_KEY_ESCAPE) { cb.key = key; Config.dirty(); }
            }
            captureIdx = -1; return true;
        }
        if (editIdx >= 0 && editIdx < Config.I.keyCmds.size()) {   // edycja treści komendy
            KeyCommands.Bind eb = Config.I.keyCmds.get(editIdx);
            if (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) editIdx = -1;
            else if (key == GLFW.GLFW_KEY_BACKSPACE && !eb.command.isEmpty()) { eb.command = eb.command.substring(0, eb.command.length() - 1); Config.dirty(); }
            else if (key == GLFW.GLFW_KEY_V && (mods & GLFW.GLFW_MOD_CONTROL) != 0) {
                String clip = client.keyboard.getClipboard().replaceAll("[\\r\\n]", " ");
                eb.command = (eb.command + clip).substring(0, Math.min(100, (eb.command + clip).length())); Config.dirty();
            }
            return true;
        }
        if (hexFocus) {
            if (key == GLFW.GLFW_KEY_ESCAPE || key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER) hexFocus = false;
            else if (key == GLFW.GLFW_KEY_BACKSPACE && !hexText.isEmpty()) hexText = hexText.substring(0, hexText.length() - 1);
            else if (key == GLFW.GLFW_KEY_V && (mods & GLFW.GLFW_MOD_CONTROL) != 0) {
                String clip = client.keyboard.getClipboard().replace("#", "").trim();
                if (clip.matches("[0-9a-fA-F]{6}")) { hexText = clip.toUpperCase(); applyHex(); }
            }
            return true;
        }
        if (searchFocus) {
            if (key == GLFW.GLFW_KEY_ESCAPE) { searchFocus = false; return true; }
            if (key == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) search = search.substring(0, search.length() - 1);
            if (key == GLFW.GLFW_KEY_V && (mods & GLFW.GLFW_MOD_CONTROL) != 0) search = (search + client.keyboard.getClipboard().replaceAll("[\\r\\n]", "")).substring(0, Math.min(40, (search + client.keyboard.getClipboard()).length()));
            return true;
        }
        if (QynqClient.MENU.matchesKey(key, scan)) { close(); return true; }
        if (tab == Tab.HUD) {   // strzałki: precyzyjne przesuwanie wybranego elementu
            int d = (mods & GLFW.GLFW_MOD_SHIFT) != 0 ? 5 : 1;
            for (Hud.Element e : Hud.ALL) if (e.id.equals(sel)) {
                Config.El c = e.cfg();
                switch (key) {
                    case GLFW.GLFW_KEY_LEFT -> c.x = Math.max(0, c.x - d / (float) width);
                    case GLFW.GLFW_KEY_RIGHT -> c.x = Math.min(1, c.x + d / (float) width);
                    case GLFW.GLFW_KEY_UP -> c.y = Math.max(0, c.y - d / (float) height);
                    case GLFW.GLFW_KEY_DOWN -> c.y = Math.min(1, c.y + d / (float) height);
                    default -> { return super.keyPressed(key, scan, mods); }
                }
                Config.dirty(); return true;
            }
        }
        return super.keyPressed(key, scan, mods);
    }
    @Override public void onFilesDropped(List<Path> paths) {
        setTab(Tab.MODS);
        for (Path p : paths) ModManager.install(p);
    }
}
