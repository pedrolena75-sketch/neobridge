package net.neoforged.neoforge.common.extensions;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.EffectCure;
import net.neoforged.neoforge.common.EffectCures;
import net.neoforged.neoforge.fluids.FluidType;

public interface ILivingEntityExtension extends IEntityExtension {
   private LivingEntity self() {
      return (LivingEntity)this;
   }

   default boolean canDrownInFluidType(FluidType type) {
      return type == FluidType.of(Fluids.WATER) && !this.self().canBreatheUnderwater();
   }

   @Override
   default boolean canSwimInFluidType(FluidType type) {
      return type == FluidType.of(Fluids.WATER) || type == FluidType.of(Fluids.LAVA);
   }

   default boolean removeEffectsCuredBy(EffectCure cure) {
      return cure == EffectCures.MILK && this.self().removeAllEffects();
   }

   default void jumpInFluid(FluidType type) {
   }

   default void sinkInFluid(FluidType type) {
   }

   default boolean moveInFluid(net.minecraft.world.level.material.FluidState state, net.minecraft.world.phys.Vec3 movementVector, double gravity) {
      return false;
   }

   default void onDamageTaken(net.neoforged.neoforge.common.damagesource.DamageContainer damageContainer) {
   }
}
