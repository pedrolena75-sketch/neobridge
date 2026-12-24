package net.neoforged.neoforge.common.extensions;

public interface IBoatExtension {
   public default boolean canBoatInFluid(net.minecraft.world.level.material.FluidState p0) {
      return false;
   }
   public default boolean canBoatInFluid(net.neoforged.neoforge.fluids.FluidType p0) {
      return false;
   }
}
