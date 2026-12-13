package pl.qynq.client;

/** Stan pomocniczy dla mixina obniżającego ogień na ekranie. */
public final class LowFire {
    /** Czy mixin wykonał matrices.push() (wymaga zbalansowanego pop()). */
    public static boolean pushed;
    public static boolean enabled() { return Modules.on("lowfire"); }
    public static float offset() { return Config.I.lowFire / 100f; }
}
