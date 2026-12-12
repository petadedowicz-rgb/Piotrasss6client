package pl.piotrasss6.client.mixin;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.client.render.RenderTickCounter;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import pl.piotrasss6.client.Modules;

@Mixin(InGameHud.class)
public class InGameHudMixin {
    /** Ukrywa wanilliowy celownik, gdy aktywny jest Custom Crosshair. */
    @Inject(method = "renderCrosshair", at = @At("HEAD"), cancellable = true)
    private void piotr$hideVanillaCrosshair(DrawContext context, RenderTickCounter tickCounter, CallbackInfo ci) {
        if (Modules.on("crosshair")) ci.cancel();
    }
}
