package pl.piotrasss6.client.mixin;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.piotrasss6.client.Config;
import pl.piotrasss6.client.SwordAnim;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {
    @Shadow protected abstract void applySwingOffset(MatrixStack matrices, Arm arm, float swingProgress);

    /** Obraca miecz wokół jego punktu zaczepienia (rolka), zanim gra nałoży własne przesunięcia. */
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"), require = 1)
    private void piotr$sword(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swingProgress,
                             ItemStack item, float equipProgress, MatrixStack matrices, VertexConsumerProvider vc, int light, CallbackInfo ci) {
        SwordAnim.active = false;
        if (hand != Hand.MAIN_HAND || !SwordAnim.enabled() || !SwordAnim.appliesTo(item, player.isUsingItem())) return;
        SwordAnim.active = true;
        matrices.push();            // izolacja: transformacja nie może przeciec na drugą rękę
        SwordAnim.pushed = true;
        float side = player.getMainArm() == Arm.RIGHT ? 1f : -1f;
        float s = Math.max(0.2f, Config.I.swordScale / 100f);
        // 1) przesuń miecz z rogu ekranu w stronę środka, 2) obróć i 3) zmniejsz wokół punktu uchwytu
        matrices.translate(Config.I.swordX / 100f * side, Config.I.swordY / 100f, 0f);
        matrices.translate(0.56f * side, -0.52f, -0.72f);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(SwordAnim.roll(swingProgress) * side));
        matrices.scale(s, s, s);
        matrices.translate(-0.56f * side, 0.52f, 0.72f);
    }

    /** Cofa naszą transformację, żeby przedmiot w drugiej ręce rysował się w swoim miejscu. */
    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"), require = 1)
    private void piotr$swordPost(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swingProgress,
                                 ItemStack item, float equipProgress, MatrixStack matrices, VertexConsumerProvider vc, int light, CallbackInfo ci) {
        if (SwordAnim.pushed) { matrices.pop(); SwordAnim.pushed = false; }
        SwordAnim.active = false;
    }

    /**
     * Po ataku gra "opuszcza" przedmiot (efekt cooldownu z 1.9+). Skaluje to opuszczanie w dół,
     * gdy działa nasza animacja (domyślnie zostaje 20% oryginalnego ruchu).
     */
    @ModifyArg(method = "renderFirstPersonItem",
               at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/item/HeldItemRenderer;applyEquipOffset(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/util/Arm;F)V"),
               index = 2, require = 0)
    private float piotr$noDip(float equipProgress) {
        return SwordAnim.active ? equipProgress * Config.I.swordDip / 100f : equipProgress;
    }

    /** Pomija domyślny łuk zamachu miecza (zastępuje go nasza animacja). */
    @Redirect(method = "renderFirstPersonItem",
              at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/item/HeldItemRenderer;applySwingOffset(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/util/Arm;F)V"),
              require = 0)
    private void piotr$swing(HeldItemRenderer self, MatrixStack matrices, Arm arm, float swingProgress) {
        if (!(SwordAnim.active && Config.I.swordNoVanilla)) this.applySwingOffset(matrices, arm, swingProgress);
    }
}
