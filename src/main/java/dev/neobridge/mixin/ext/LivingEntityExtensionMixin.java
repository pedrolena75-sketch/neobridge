package dev.neobridge.mixin.ext;

import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.extensions.ILivingEntityExtension;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(LivingEntity.class)
public abstract class LivingEntityExtensionMixin implements ILivingEntityExtension {
}
