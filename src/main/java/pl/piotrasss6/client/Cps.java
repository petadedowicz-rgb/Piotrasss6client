package pl.piotrasss6.client;

import net.minecraft.client.MinecraftClient;
import org.lwjgl.glfw.GLFW;

/** Licznik CPS oparty o odczyt stanu przycisków myszy co klatkę (bez mixinów). */
public final class Cps {
    private static final class Ring {
        final long[] a = new long[256]; int head, size;
        void add(long t) { if (size == a.length) { head = (head + 1) % a.length; size--; } a[(head + size) % a.length] = t; size++; }
        int count(long now) { while (size > 0 && now - a[head] > 1_000_000_000L) { head = (head + 1) % a.length; size--; } return size; }
    }
    private static final Ring L = new Ring(), R = new Ring();
    private static boolean pl, pr;
    public static boolean leftDown, rightDown;

    public static void poll(MinecraftClient mc) {
        long w = mc.getWindow().getHandle();
        boolean l = GLFW.glfwGetMouseButton(w, GLFW.GLFW_MOUSE_BUTTON_LEFT) == GLFW.GLFW_PRESS;
        boolean r = GLFW.glfwGetMouseButton(w, GLFW.GLFW_MOUSE_BUTTON_RIGHT) == GLFW.GLFW_PRESS;
        boolean menu = mc.currentScreen != null;
        if (!menu) {
            long now = System.nanoTime();
            if (l && !pl) L.add(now);
            if (r && !pr) R.add(now);
        }
        pl = l; pr = r;
        leftDown = l && !menu; rightDown = r && !menu;
    }
    public static int left() { return L.count(System.nanoTime()); }
    public static int right() { return R.count(System.nanoTime()); }
}
