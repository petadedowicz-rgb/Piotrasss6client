package pl.piotrasss6.client.mixin;

import net.minecraft.client.option.SimpleOption;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Pozwala ustawić wartość opcji poza zakresem suwaka (gamma 16 dla Fullbright, FOV poniżej 30 dla Zoom). */
@Mixin(SimpleOption.class)
public interface SimpleOptionAccessor<T> {
    @Accessor("value") void piotr$setRaw(T value);
}
