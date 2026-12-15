package pl.qynq.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;

import java.util.List;

/** Klawisze przypisane do komend (np. /spawn) lub wiadomości na czacie. Edycja w zakładce KLAWISZE. */
public final class KeyCommands {
    public static class Bind {
        public String command = "";
        public int key = -1;          // kod GLFW, -1 = brak
        public boolean enabled = true;
    }

    private static boolean[] prev = new boolean[0];
    private static long lastSend;

    public static void tick(MinecraftClient mc) {
        List<Bind> l = Config.I.keyCmds;
        if (prev.length != l.size()) prev = new boolean[l.size()];
        if (mc.getWindow() == null) return;
        long w = mc.getWindow().getHandle();
        boolean allowed = Modules.on("keycmds") && mc.player != null && mc.currentScreen == null;
        for (int i = 0; i < l.size(); i++) {
            Bind b = l.get(i);
            boolean down = b.enabled && b.key >= 0 && InputUtil.isKeyPressed(w, b.key);
            if (down && !prev[i] && allowed) send(mc, b.command);   // tylko w momencie wciśnięcia
            prev[i] = down;
        }
    }

    public static void send(MinecraftClient mc, String cmd) {
        cmd = cmd == null ? "" : cmd.trim();
        long now = System.currentTimeMillis();
        if (cmd.isEmpty() || mc.getNetworkHandler() == null || now - lastSend < 300) return;
        lastSend = now;
        if (cmd.startsWith("/")) mc.getNetworkHandler().sendChatCommand(cmd.substring(1));
        else mc.getNetworkHandler().sendChatMessage(cmd);
    }

    public static String keyName(int code) {
        return InputUtil.fromKeyCode(code, -1).getLocalizedText().getString();
    }

    /** Opis konfliktu klawisza (z klawiszem gry lub inną komendą) albo null. */
    public static String conflict(MinecraftClient mc, List<Bind> l, int idx) {
        Bind b = l.get(idx);
        if (b.key < 0 || !b.enabled) return null;
        for (int i = 0; i < l.size(); i++)
            if (i != idx && l.get(i).enabled && l.get(i).key == b.key) return I18n.t("Ten klawisz jest przypisany też do innej komendy");
        for (KeyBinding kb : mc.options.allKeys)
            if (kb.matchesKey(b.key, -1)) return I18n.t("Konflikt z klawiszem gry: ") + Text.translatable(kb.getTranslationKey()).getString();
        return null;
    }
}
