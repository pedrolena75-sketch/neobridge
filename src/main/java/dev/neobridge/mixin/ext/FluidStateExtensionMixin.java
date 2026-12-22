package dev.neobridge.mixin.ext;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.common.extensions.IFluidStateExtension;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(FluidState.class)
public abstract class FluidStateExtensionMixin implements IFluidStateExtension {
   public float getExplosionResistance(BlockGetter level, BlockPos pos, Explosion explosion) {
      return ((FluidState)(Object)this).getExplosionResistance();
   }
}
