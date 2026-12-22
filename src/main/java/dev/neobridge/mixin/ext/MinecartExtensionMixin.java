package dev.neobridge.mixin.ext;

import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.neoforged.neoforge.common.extensions.IAbstractMinecartExtension;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(AbstractMinecart.class)
public abstract class MinecartExtensionMixin implements IAbstractMinecartExtension {
}
