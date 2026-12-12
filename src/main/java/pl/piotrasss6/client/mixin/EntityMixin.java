package pl.piotrasss6.client.mixin;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.piotrasss6.client.Freelook;

@Mixin(Entity.class)
public abstract class EntityMixin {
    /** Podczas freelook ruch myszy obraca kamerę, a nie gracza. */
    @Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true, require = 0)
    private void piotr$freelookMouse(double dx, double dy, CallbackInfo ci) {
        if (Freelook.active && (Object) this == MinecraftClient.getInstance().player) {
            Freelook.look(dx, dy);
            ci.cancel();
        }
    }
}
