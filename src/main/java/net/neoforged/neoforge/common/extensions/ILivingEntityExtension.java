/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.extensions;

import net.neoforged.neoforge.common.damagesource.DamageContainer;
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
      return type == FluidType.of(Fluids.WATER) ? !this.self().canBreatheUnderwater() : type.canDrownIn(this.self());
   }

   @Override
   default boolean canSwimInFluidType(FluidType type) {
      return type == FluidType.of(Fluids.WATER) ? !this.self().isSensitiveToWater() : IEntityExtension.super.canSwimInFluidType(type);
   }

   default boolean removeEffectsCuredBy(EffectCure cure) {
      return cure == EffectCures.MILK && this.self().removeAllEffects();
   }

   default void jumpInFluid(FluidType type) {
      // a velocidade de nado so conta na agua
      double speed = type == FluidType.of(Fluids.WATER) ? this.self().getAttributeValue(net.neoforged.neoforge.common.NeoForgeMod.SWIM_SPEED) : 1.0;
      this.self().setDeltaMovement(this.self().getDeltaMovement().add(0.0, 0.04F * speed, 0.0));
   }

   default void sinkInFluid(FluidType type) {
      // a velocidade de nado so conta na agua
      double speed = type == FluidType.of(Fluids.WATER) ? this.self().getAttributeValue(net.neoforged.neoforge.common.NeoForgeMod.SWIM_SPEED) : 1.0;
      this.self().setDeltaMovement(this.self().getDeltaMovement().add(0.0, -0.04F * speed, 0.0));
   }

   default boolean moveInFluid(net.minecraft.world.level.material.FluidState state, net.minecraft.world.phys.Vec3 movementVector, double gravity) {
      return ((IFluidStateExtension)(Object)state).move(this.self(), movementVector, gravity);
   }

   // do NeoForge 21.4 (LGPL 2.1), sem alteracoes
   default void onDamageTaken(DamageContainer damageContainer) {}
}
