package pl.piotrasss6.client.mixin;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.piotrasss6.client.Config;
import pl.piotrasss6.client.SwordAnim;

@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {
    @Shadow protected abstract void applySwingOffset(MatrixStack matrices, Arm arm, float swingProgress);

    /** Obraca miecz wokół jego punktu zaczepienia (rolka), zanim gra nałoży własne przesunięcia. */
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"), require = 0)
    private void piotr$sword(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swingProgress,
                             ItemStack item, float equipProgress, MatrixStack matrices, VertexConsumerProvider vc, int light, CallbackInfo ci) {
        SwordAnim.active = false;
        if (hand != Hand.MAIN_HAND || !SwordAnim.enabled() || !item.isIn(ItemTags.SWORDS)) return;
        SwordAnim.active = true;
        float side = player.getMainArm() == Arm.RIGHT ? 1f : -1f;
        matrices.translate(0.56f * side, -0.52f, -0.72f);
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(SwordAnim.roll(swingProgress) * side));
        matrices.translate(-0.56f * side, 0.52f, 0.72f);
    }

    /** Pomija domyślny łuk zamachu miecza (zastępuje go nasza animacja). */
    @Redirect(method = "renderFirstPersonItem",
              at = @At(value = "INVOKE", target = "Lnet/minecraft/client/render/item/HeldItemRenderer;applySwingOffset(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/util/Arm;F)V"),
              require = 0)
    private void piotr$swing(HeldItemRenderer self, MatrixStack matrices, Arm arm, float swingProgress) {
        if (!(SwordAnim.active && Config.I.swordNoVanilla)) this.applySwingOffset(matrices, arm, swingProgress);
    }
}
