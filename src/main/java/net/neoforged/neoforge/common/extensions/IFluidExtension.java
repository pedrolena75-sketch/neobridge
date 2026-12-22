package net.neoforged.neoforge.common.extensions;

import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidType;

public interface IFluidExtension {
   default FluidType getFluidType() {
      return FluidType.of((Fluid)this);
   }
}
