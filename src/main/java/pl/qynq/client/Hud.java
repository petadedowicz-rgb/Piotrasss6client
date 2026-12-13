package pl.qynq.client;

import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;

import java.util.*;

/** Elementy HUD: renderowanie, pozycje, skala, kolory, profile. */
public final class Hud {
    public static final List<Element> ALL = new ArrayList<>();
    public static boolean editing;

    public static void init() {
        ALL.add(new Text("fps", "FPS Counter", "Liczba klatek na sekundę", .01f, .01f, true, (mc, ed) -> new String[]{"FPS: " + mc.getCurrentFps()}));
        ALL.add(new Text("cps", "CPS Counter", "Kliknięcia na sekundę (LPM | PPM)", .01f, .06f, true, (mc, ed) -> new String[]{"CPS: " + Cps.left() + " | " + Cps.right()}));
        ALL.add(new Text("ping", "Ping Display", "Opóźnienie do serwera", .01f, .11f, true, (mc, ed) -> {
            if (mc.isInSingleplayer()) return new String[]{"Ping: " + I18n.t("local")};
            PlayerListEntry pe = mc.getNetworkHandler() == null ? null : mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
            return new String[]{"Ping: " + (pe == null ? "?" : pe.getLatency() + " ms")};
        }));
        ALL.add(new Text("coords", "Coordinates HUD", "Współrzędne XYZ i kierunek", .01f, .16f, true, (mc, ed) -> {
            var p = mc.player;
            return new String[]{"XYZ: " + f1(p.getX()) + " " + f1(p.getY()) + " " + f1(p.getZ()), I18n.t("Facing: ") + p.getHorizontalFacing().asString()};
        }));
        ALL.add(new Text("biome", "Biome & World", "Biom i wymiar", .01f, .24f, false, (mc, ed) -> {
            String b = mc.world.getBiome(mc.player.getBlockPos()).getKey().map(k -> k.getValue().getPath()).orElse("?");
            return new String[]{I18n.t("Biome: ") + b.replace('_', ' '), I18n.t("World: ") + mc.world.getRegistryKey().getValue().getPath()};
        }));
        ALL.add(new Text("effects", "Potion Effects", "Aktywne efekty mikstur", .80f, .30f, true, (mc, ed) -> {
            List<String> l = new ArrayList<>();
            for (StatusEffectInstance e : mc.player.getStatusEffects()) {
                int amp = e.getAmplifier();
                String t = e.isInfinite() ? "**" : (e.getDuration() / 20 / 60) + ":" + String.format("%02d", (e.getDuration() / 20) % 60);
                l.add(e.getEffectType().value().getName().getString() + (amp > 0 ? " " + (amp + 1) : "") + "  " + t);
            }
            if (l.isEmpty() && ed) { l.add("Speed 2  0:30"); l.add("Strength  1:00"); }
            return l.toArray(new String[0]);
        }));
        ALL.add(new Armor());
        ALL.add(new Keys());
        HudRenderCallback.EVENT.register(Hud::render);
    }

    private static void render(DrawContext c, RenderTickCounter t) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.options.hudHidden) return;
        Cps.poll(mc);
        for (Element e : ALL) e.render(c, mc, editing);
        Modules.hudRender(c, mc);
    }

    static String f1(double d) { long v = Math.round(d * 10); return (v < 0 && v > -10 ? "-" : "") + (v / 10) + "." + Math.abs(v % 10); }

    // ---- profile ----
    public static void saveProfile(String name) {
        Map<String, Config.El> m = new LinkedHashMap<>();
        for (Element e : ALL) m.put(e.id, e.cfg().copy());
        Config.I.profiles.put(name, m); Config.dirty();
    }
    public static void loadProfile(String name) {
        Map<String, Config.El> m = Config.I.profiles.get(name);
        if (m == null) return;
        for (var en : m.entrySet()) Config.I.hud.put(en.getKey(), en.getValue().copy());
        Config.dirty();
    }

    // ---- elementy ----
    public abstract static class Element {
        public final String id, title, description;
        final float dx, dy; boolean defOn;
        int cw, ch;
        public float sx, sy, sw, sh;   // ostatnie granice na ekranie (do przeciągania)
        Element(String id, String title, String desc, float dx, float dy, boolean defOn) {
            this.id = id; this.title = title; this.description = desc; this.dx = dx; this.dy = dy; this.defOn = defOn;
        }
        public Config.El cfg() {
            Config.El c = Config.I.hud.get(id);
            if (c == null) { c = new Config.El(); c.x = dx; c.y = dy; c.enabled = defOn; Config.I.hud.put(id, c); }
            return c;
        }
        public void reset() { Config.I.hud.remove(id); cfg(); Config.dirty(); }
        abstract boolean measure(MinecraftClient mc, boolean edit);
        abstract void draw(DrawContext c, MinecraftClient mc, int x, int y, int col);

        final void render(DrawContext c, MinecraftClient mc, boolean edit) {
            Config.El e = cfg();
            if (!e.enabled || !measure(mc, edit)) { sw = 0; return; }
            int pad = 3, w = cw + pad * 2, h = ch + pad * 2;
            float sc = MathHelper.clamp(e.scale, .3f, 4f);
            int W = mc.getWindow().getScaledWidth(), H = mc.getWindow().getScaledHeight();
            sw = w * sc; sh = h * sc;
            sx = MathHelper.clamp(e.x * W, 0, Math.max(0, W - sw));
            sy = MathHelper.clamp(e.y * H, 0, Math.max(0, H - sh));
            int al = MathHelper.clamp((int) (e.opacity * 255), 10, 255);
            int col = (al << 24) | (e.color & 0xFFFFFF);
            MatrixStack m = c.getMatrices();
            m.push(); m.translate(sx, sy, 0f); m.scale(sc, sc, 1f);
            if (e.bg) c.fill(0, 0, w, h, (((int) (0x99 * e.opacity)) << 24) | 0x0A0A0A);
            c.fill(0, 0, 1, h, col);
            draw(c, mc, pad, pad, col);
            m.pop();
        }
    }

    interface Lines { String[] get(MinecraftClient mc, boolean edit); }

    static final class Text extends Element {
        final Lines f; String[] cur;
        Text(String id, String t, String d, float x, float y, boolean on, Lines f) { super(id, t, d, x, y, on); this.f = f; }
        long lastNs; boolean lastEdit;
        boolean measure(MinecraftClient mc, boolean edit) {
            long now = System.nanoTime();
            if (cur == null || edit != lastEdit || now - lastNs > 100_000_000L) {   // odświeżaj ~10x/s, nie co klatkę
                lastNs = now; lastEdit = edit;
                String[] n = f.get(mc, edit);
                if (n == null || n.length == 0) { cur = null; return false; }
                cur = n;
                int w = 0; for (String s : cur) w = Math.max(w, mc.textRenderer.getWidth(s));
                cw = w; ch = cur.length * 10 - 1;
            }
            return true;
        }
        void draw(DrawContext c, MinecraftClient mc, int x, int y, int col) {
            for (int i = 0; i < cur.length; i++) c.drawText(mc.textRenderer, cur[i], x, y + i * 10, col, true);
        }
    }

    static final class Armor extends Element {
        static final EquipmentSlot[] S = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        final ItemStack[] st = new ItemStack[5]; final String[] tx = new String[5]; final int[] cl = new int[5], tw = new int[5];
        int n; ItemStack[] sample;
        Armor() { super("armor", "Armor HUD", "Pancerz i jego wytrzymałość", .90f, .40f, true); }

        private void add(MinecraftClient mc, ItemStack s) {
            st[n] = s;
            int mode = Config.I.armorText;
            if (s.isDamageable()) {
                int max = s.getMaxDamage(), left = max - s.getDamage();
                tx[n] = mode == 2 ? "" : (mode == 1 ? (100 * left / Math.max(1, max)) + "%" : left + "/" + max);
                cl[n] = MathHelper.hsvToRgb(Math.max(0f, (float) left / max) / 3f, 1f, 1f) | 0xFF000000;
            } else { tx[n] = mode != 2 && s.getCount() > 1 ? "x" + s.getCount() : ""; cl[n] = 0xFFFFFFFF; }
            tw[n] = mc.textRenderer.getWidth(tx[n]); n++;
        }

        boolean measure(MinecraftClient mc, boolean edit) {
            n = 0;
            boolean any = false;
            for (EquipmentSlot s : S) if (!mc.player.getEquippedStack(s).isEmpty()) any = true;
            if (!any && edit && sample == null)
                sample = new ItemStack[]{new ItemStack(Items.DIAMOND_HELMET), new ItemStack(Items.DIAMOND_CHESTPLATE), new ItemStack(Items.DIAMOND_LEGGINGS), new ItemStack(Items.DIAMOND_BOOTS)};
            for (int i = 0; i < 4; i++) {
                ItemStack s = any ? mc.player.getEquippedStack(S[i]) : (edit ? sample[i] : ItemStack.EMPTY);
                if (!s.isEmpty()) add(mc, s);
            }
            if (Config.I.armorHand) { ItemStack h = mc.player.getMainHandStack(); if (!h.isEmpty()) add(mc, h); }
            if (n == 0) return false;
            boolean showText = Config.I.armorText != 2;
            if (Config.I.armorHorizontal) {
                int w = 0; for (int i = 0; i < n; i++) w += Math.max(18, tw[i] + 2);
                cw = w; ch = 16 + (showText ? 10 : 0);
            } else {
                int mw = 0; for (int i = 0; i < n; i++) mw = Math.max(mw, tw[i]);
                cw = showText ? 20 + mw : 16; ch = n * 18 - 2;
            }
            return true;
        }

        void draw(DrawContext c, MinecraftClient mc, int x, int y, int col) {
            boolean h = Config.I.armorHorizontal;
            int cx = x;
            for (int i = 0; i < n; i++) {
                if (h) {
                    int w = Math.max(18, tw[i] + 2);
                    c.drawItem(st[i], cx + (w - 16) / 2, y);
                    if (!tx[i].isEmpty()) c.drawText(mc.textRenderer, tx[i], cx + (w - tw[i]) / 2, y + 18, cl[i], true);
                    cx += w;
                } else {
                    c.drawItem(st[i], x, y + i * 18);
                    if (!tx[i].isEmpty()) c.drawText(mc.textRenderer, tx[i], x + 20, y + i * 18 + 4, cl[i], true);
                }
            }
        }
    }

    static final class Keys extends Element {
        static final int K = 18, G = 2;
        final float[] a = new float[7]; long last = System.nanoTime();
        Keys() { super("keystrokes", "Keystrokes", "WASD, LPM, PPM, SPACE", .01f, .55f, true); }
        boolean measure(MinecraftClient mc, boolean edit) { cw = K * 3 + G * 2; ch = K * 3 + G * 3 + 10; return true; }
        void draw(DrawContext c, MinecraftClient mc, int x, int y, int col) {
            long now = System.nanoTime(); float dt = Math.min(.1f, (now - last) / 1e9f); last = now;
            float f = 1f - (float) Math.exp(-dt * 22f);
            GameOptions o = mc.options;
            boolean[] p = {o.forwardKey.isPressed(), o.leftKey.isPressed(), o.backKey.isPressed(), o.rightKey.isPressed(), Cps.leftDown, Cps.rightDown, o.jumpKey.isPressed()};
            for (int i = 0; i < 7; i++) a[i] += ((p[i] ? 1f : 0f) - a[i]) * f;
            int s = K + G;
            key(c, mc, x + s, y, K, K, "W", a[0], col);
            key(c, mc, x, y + s, K, K, "A", a[1], col);
            key(c, mc, x + s, y + s, K, K, "S", a[2], col);
            key(c, mc, x + 2 * s, y + s, K, K, "D", a[3], col);
            int hw = (cw - G) / 2;
            key(c, mc, x, y + 2 * s, hw, K, "LMB", a[4], col);
            key(c, mc, x + hw + G, y + 2 * s, hw, K, "RMB", a[5], col);
            key(c, mc, x, y + 3 * s, cw, 10, null, a[6], col);
        }
        static int lerp(int c1, int c2, float t) {
            int r = 0;
            for (int sh = 24; sh >= 0; sh -= 8) r |= (int) (((c1 >> sh) & 255) + ((((c2 >> sh) & 255) - ((c1 >> sh) & 255)) * t)) << sh;
            return r;
        }
        void key(DrawContext c, MinecraftClient mc, int x, int y, int w, int h, String label, float t, int col) {
            int al = col >>> 24;
            int bg = lerp(0x99111111, ((int) (0xE0 * al / 255f) << 24) | (col & 0xFFFFFF), t);
            c.fill(x, y, x + w, y + h, bg);
            int fg = lerp(col, al << 24, t);
            if (label != null) c.drawText(mc.textRenderer, label, x + (w - mc.textRenderer.getWidth(label)) / 2, y + (h - 8) / 2, fg, false);
            else c.fill(x + w / 2 - 8, y + 4, x + w / 2 + 8, y + 5, fg);
        }
    }
}
