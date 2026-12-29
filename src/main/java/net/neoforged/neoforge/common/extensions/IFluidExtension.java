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
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidType;

public interface IFluidExtension {
   default FluidType getFluidType() {
      return FluidType.of((Fluid)this);
   }

   // do NeoForge 21.4 (LGPL 2.1), sem alteracoes
   @SuppressWarnings("deprecation")
   default float getExplosionResistance(FluidState state, BlockGetter level, BlockPos pos, Explosion explosion) {
      return state.getExplosionResistance();
   }

   default boolean move(FluidState state, LivingEntity entity, Vec3 movementVector, double gravity) {
      return getFluidType().move(state, entity, movementVector, gravity);
   }

   default boolean canConvertToSource(FluidState state, ServerLevel level, BlockPos pos) {
      return getFluidType().canConvertToSource(state, level, pos);
   }

   default boolean supportsBoating(FluidState state, AbstractBoat boat) {
      return getFluidType().supportsBoating(state, boat);
   }

   @Nullable
   default PathType getBlockPathType(FluidState state, BlockGetter level, BlockPos pos, @org.jetbrains.annotations.Nullable Mob mob, boolean canFluidLog) {
      return getFluidType().getBlockPathType(state, level, pos, mob, canFluidLog);
   }

   @Nullable
   default PathType getAdjacentBlockPathType(FluidState state, BlockGetter level, BlockPos pos, @org.jetbrains.annotations.Nullable Mob mob, PathType originalType) {
      return getFluidType().getAdjacentBlockPathType(state, level, pos, mob, originalType);
   }

   default boolean canHydrate(FluidState state, BlockGetter getter, BlockPos pos, BlockState source, BlockPos sourcePos) {
      return getFluidType().canHydrate(state, getter, pos, source, sourcePos);
   }

   default boolean canExtinguish(FluidState state, BlockGetter getter, BlockPos pos) {
      return getFluidType().canExtinguish(state, getter, pos);
   }
}
