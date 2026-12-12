package pl.piotrasss6.client;

import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.math.MathHelper;

/** Animacja zamachu mieczem: pion -> przewrót w bok (czubek w lewo) -> chwila w poziomie -> powrót do pionu. */
public final class SwordAnim {
    /** Ustawiane przez mixin na czas renderowania jednego miecza (odczytuje je redirect domyślnego zamachu). */
    public static boolean active;
    /** Czy mixin wykonał matrices.push() (musi być zbalansowany pop() na końcu renderowania). */
    public static boolean pushed;

    public static boolean enabled() { return Modules.on("swordanim"); }

    /** Czy animacja/rozmiar/pozycja dotyczy tego przedmiotu (zależnie od ustawienia "Zastosuj do"). */
    public static boolean appliesTo(ItemStack s, boolean usingItem) {
        if (s.isEmpty() || usingItem) return false;                       // jedzenie, łuk, tarcza itp. zostają bez zmian
        if (s.isIn(ItemTags.SWORDS)) return true;
        int m = Config.I.animTarget;
        if (m == 0) return false;
        if (m == 1) return s.contains(DataComponentTypes.TOOL);           // kilof, siekiera, łopata, motyka, nożyce
        return !s.isOf(Items.FILLED_MAP) && !s.isOf(Items.CROSSBOW);      // wszystko poza mapami i kuszą
    }

    private static float smooth(float t) { t = MathHelper.clamp(t, 0f, 1f); return t * t * (3f - 2f * t); }

    /** @param p postęp zamachu 0..1 (swingProgress z gry) @return obrót w stopniach wokół osi widzenia */
    public static float roll(float p) {
        float k;
        if (p <= 0f) k = 0f;
        else if (p < 0.25f) k = smooth(p / 0.25f);          // szybkie przewrócenie w bok
        else if (p < 0.60f) k = 1f;                          // chwila w poziomie
        else k = 1f - smooth((p - 0.60f) / 0.40f);           // powrót do pionu
        return Config.I.swordIdle + (Config.I.swordAngle - Config.I.swordIdle) * k;
    }
}
