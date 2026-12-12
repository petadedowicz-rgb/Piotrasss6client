package pl.piotrasss6.client;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.Perspective;
import net.minecraft.util.math.MathHelper;

/** Freelook: kamera obraca się niezależnie od postaci (mixiny Entity i Camera korzystają z tych pól). */
public final class Freelook {
    public static boolean active;
    public static float yaw, pitch;
    private static Perspective saved;

    public static void start(MinecraftClient mc) {
        if (active || mc.player == null) return;
        active = true;
        yaw = mc.player.getYaw(); pitch = mc.player.getPitch();
        saved = mc.options.getPerspective();
        if (Config.I.freelookThirdPerson && saved.isFirstPerson()) mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
    }

    public static void stop(MinecraftClient mc) {
        if (!active) return;
        active = false;
        if (saved != null && mc.options != null) mc.options.setPerspective(saved);
        saved = null;
    }

    public static void look(double dx, double dy) {
        yaw += (float) dx * 0.15f;
        pitch = MathHelper.clamp(pitch + (float) dy * 0.15f, -90f, 90f);
    }

    public static void tick(MinecraftClient mc) {
        if (mc.player == null || mc.options == null) { active = false; saved = null; return; }
        if (!Modules.on("freelook") || mc.currentScreen != null) { stop(mc); return; }
        KeyBinding k = Modules.FREELOOK;
        if (Config.I.freelookToggle) { while (k.wasPressed()) { if (active) stop(mc); else start(mc); } }
        else if (k.isPressed()) start(mc); else stop(mc);
    }
}
