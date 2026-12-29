/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.extensions;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.vehicle.AbstractBoat;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.FluidType;

public interface IFluidStateExtension {
   private FluidState self() {
      return (FluidState)(Object)this;
   }

   default FluidType getFluidType() {
      return ((IFluidExtension)((FluidState)(Object)this).getType()).getFluidType();
   }

   // do NeoForge 21.4 (LGPL 2.1), sem alteracoes
   default float getExplosionResistance(BlockGetter level, BlockPos pos, Explosion explosion) {
      return ((IFluidExtension)self().getType()).getExplosionResistance(self(), level, pos, explosion);
   }

   default boolean move(LivingEntity entity, Vec3 movementVector, double gravity) {
      return ((IFluidExtension)self().getType()).move(self(), entity, movementVector, gravity);
   }

   default boolean canConvertToSource(ServerLevel level, BlockPos pos) {
      return ((IFluidExtension)self().getType()).canConvertToSource(self(), level, pos);
   }

   default boolean supportsBoating(AbstractBoat boat) {
      return ((IFluidExtension)self().getType()).supportsBoating(self(), boat);
   }

   @Nullable
   default PathType getBlockPathType(BlockGetter level, BlockPos pos, @org.jetbrains.annotations.Nullable Mob mob, boolean canFluidLog) {
      return ((IFluidExtension)self().getType()).getBlockPathType(self(), level, pos, mob, canFluidLog);
   }

   @Nullable
   default PathType getAdjacentBlockPathType(BlockGetter level, BlockPos pos, @org.jetbrains.annotations.Nullable Mob mob, PathType originalType) {
      return ((IFluidExtension)self().getType()).getAdjacentBlockPathType(self(), level, pos, mob, originalType);
   }

   default boolean canHydrate(BlockGetter getter, BlockPos pos, BlockState source, BlockPos sourcePos) {
      return ((IFluidExtension)self().getType()).canHydrate(self(), getter, pos, source, sourcePos);
   }

   default boolean canExtinguish(BlockGetter getter, BlockPos pos) {
      return ((IFluidExtension)self().getType()).canExtinguish(self(), getter, pos);
   }
}
