package net.neoforged.neoforge.common.extensions;

import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.FluidType;

public interface IFluidStateExtension {
   default FluidType getFluidType() {
      return ((IFluidExtension)((FluidState)(Object)this).getType()).getFluidType();
   }
}
