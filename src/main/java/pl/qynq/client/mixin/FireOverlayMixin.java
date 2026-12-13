package pl.qynq.client.mixin;

import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.qynq.client.LowFire;

@Mixin(InGameOverlayRenderer.class)
public class FireOverlayMixin {
    /** Obniża nakładkę ognia (domyślnie o 0,3 jednostki), żeby nie zasłaniała pół ekranu. */
    @Inject(method = "renderFireOverlay", at = @At("HEAD"), require = 1)
    private static void piotr$fireStart(MatrixStack matrices, VertexConsumerProvider vertexConsumers, CallbackInfo ci) {
        if (LowFire.enabled()) {
            matrices.push();
            matrices.translate(0f, -LowFire.offset(), 0f);
            LowFire.pushed = true;
        }
    }

    @Inject(method = "renderFireOverlay", at = @At("RETURN"), require = 1)
    private static void piotr$fireEnd(MatrixStack matrices, VertexConsumerProvider vertexConsumers, CallbackInfo ci) {
        if (LowFire.pushed) { matrices.pop(); LowFire.pushed = false; }
    }
}
