package dev.neobridge.mixin.ext;

import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.common.extensions.IMobEffectExtension;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(MobEffect.class)
public abstract class MobEffectExtensionMixin implements IMobEffectExtension {
}
