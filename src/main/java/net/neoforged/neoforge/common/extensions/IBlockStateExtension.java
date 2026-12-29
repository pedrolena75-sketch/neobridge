/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.extensions;

import java.util.Optional;
import java.util.function.BiConsumer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.SignalGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.enums.BubbleColumnDirection;
import net.neoforged.neoforge.common.util.TriState;
import org.jetbrains.annotations.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.common.ItemAbility;

/** Delegam para IBlockExtension do bloco, como no NeoForge. (getAppearance ja e fornecido pelo Fabric API.) */
public interface IBlockStateExtension {
   private BlockState self() {
      return (BlockState)this;
   }

   private IBlockExtension block() {
      return (IBlockExtension)this.self().getBlock();
   }

   default ItemStack getCloneItemStack(HitResult target, LevelReader level, BlockPos pos, Player player) {
      return this.block().getCloneItemStack(this.self(), target, level, pos, player);
   }

   default float getEnchantPowerBonus(LevelReader level, BlockPos pos) {
      return this.block().getEnchantPowerBonus(this.self(), level, pos);
   }

   default int getFlammability(BlockGetter level, BlockPos pos, Direction direction) {
      return this.block().getFlammability(this.self(), level, pos, direction);
   }

   default boolean isFlammable(BlockGetter level, BlockPos pos, Direction direction) {
      return this.block().isFlammable(this.self(), level, pos, direction);
   }

   default int getFireSpreadSpeed(BlockGetter level, BlockPos pos, Direction direction) {
      return this.block().getFireSpreadSpeed(this.self(), level, pos, direction);
   }

   default void onCaughtFire(Level level, BlockPos pos, Direction direction, LivingEntity igniter) {
      this.block().onCaughtFire(this.self(), level, pos, direction, igniter);
   }

   default boolean onDestroyedByPlayer(Level level, BlockPos pos, Player player, boolean willHarvest, FluidState fluid) {
      return this.block().onDestroyedByPlayer(this.self(), level, pos, player, willHarvest, fluid);
   }

   default BlockState getToolModifiedState(UseOnContext context, ItemAbility itemAbility, boolean simulate) {
      return this.block().getToolModifiedState(this.self(), context, itemAbility, simulate);
   }

   default boolean canHarvestBlock(BlockGetter level, BlockPos pos, Player player) {
      return this.block().canHarvestBlock(this.self(), level, pos, player);
   }

   default boolean isLadder(LevelReader level, BlockPos pos, LivingEntity entity) {
      return this.block().isLadder(this.self(), level, pos, entity);
   }

   default SoundType getSoundType(LevelReader level, BlockPos pos, Entity entity) {
      return this.block().getSoundType(this.self(), level, pos, entity);
   }

   default float getExplosionResistance(BlockGetter level, BlockPos pos, Explosion explosion) {
      return this.block().getExplosionResistance(this.self(), level, pos, explosion);
   }

   default int getLightEmission(BlockGetter level, BlockPos pos) {
      return this.block().getLightEmission(this.self(), level, pos);
   }

   default BlockState rotate(LevelAccessor level, BlockPos pos, Rotation direction) {
      return this.block().rotate(this.self(), level, pos, direction);
   }

   default boolean addLandingEffects(ServerLevel level, BlockPos pos, BlockState state2, LivingEntity entity, int numberOfParticles) {
      return this.block().addLandingEffects(this.self(), level, pos, state2, entity, numberOfParticles);
   }

   default boolean addRunningEffects(Level level, BlockPos pos, Entity entity) {
      return this.block().addRunningEffects(this.self(), level, pos, entity);
   }

   default boolean canDropFromExplosion(BlockGetter level, BlockPos pos, Explosion explosion) {
      return this.block().canDropFromExplosion(this.self(), level, pos, explosion);
   }

   default boolean canEntityDestroy(BlockGetter level, BlockPos pos, Entity entity) {
      return this.block().canEntityDestroy(this.self(), level, pos, entity);
   }

   default boolean canStickTo(BlockState other) {
      return this.block().canStickTo(this.self(), other);
   }

   default float getFriction(LevelReader level, BlockPos pos, Entity entity) {
      return this.block().getFriction(this.self(), level, pos, entity);
   }

   default boolean getWeakChanges(LevelReader level, BlockPos pos) {
      return this.block().getWeakChanges(this.self(), level, pos);
   }

   default boolean hidesNeighborFace(BlockGetter level, BlockPos pos, BlockState neighborState, Direction dir) {
      return this.block().hidesNeighborFace(level, pos, this.self(), neighborState, dir);
   }

   default void onBlockExploded(Level level, BlockPos pos, Explosion explosion) {
      this.block().onBlockExploded(this.self(), level, pos, explosion);
   }

   default void onNeighborChange(LevelReader level, BlockPos pos, BlockPos neighbor) {
      this.block().onNeighborChange(this.self(), level, pos, neighbor);
   }

   default boolean supportsExternalFaceHiding() {
      return this.block().supportsExternalFaceHiding(this.self());
   }

   default boolean isConduitFrame(LevelReader level, BlockPos pos, BlockPos conduit) {
      return this.block().isConduitFrame(this.self(), level, pos, conduit);
   }

   // do NeoForge 21.4 (LGPL 2.1), sem alteracoes
   default boolean hasDynamicLightEmission() {
      return this.block().hasDynamicLightEmission(self());
   }

   default void onDestroyedByPushReaction(Level level, BlockPos pos, Direction pushDirection, FluidState fluid) {
      this.block().onDestroyedByPushReaction(self(), level, pos, pushDirection, fluid);
   }

   default boolean isBed(BlockGetter level, BlockPos pos, LivingEntity sleeper) {
      return this.block().isBed(self(), level, pos, sleeper);
   }

   default Optional<ServerPlayer.RespawnPosAngle> getRespawnPosition(EntityType<?> type, LevelReader level, BlockPos pos, float orientation) {
      return this.block().getRespawnPosition(self(), type, level, pos, orientation);
   }

   default void setBedOccupied(Level level, BlockPos pos, LivingEntity sleeper, boolean occupied) {
      this.block().setBedOccupied(self(), level, pos, sleeper, occupied);
   }

   default Direction getBedDirection(LevelReader level, BlockPos pos) {
      return this.block().getBedDirection(self(), level, pos);
   }

   default ItemStack getCloneItemStack(BlockPos pos, LevelReader level, boolean includeData, Player player) {
      return this.block().getCloneItemStack(level, pos, self(), includeData, player);
   }

   default TriState canSustainPlant(BlockGetter level, BlockPos soilPosition, Direction facing, BlockState plant) {
      return this.block().canSustainPlant(self(), level, soilPosition, facing, plant);
   }

   default boolean onTreeGrow(LevelReader level, BiConsumer<BlockPos, BlockState> placeFunction, RandomSource randomSource, BlockPos pos, TreeConfiguration config) {
      return this.block().onTreeGrow(self(), level, placeFunction, randomSource, pos, config);
   }

   default boolean isFertile(BlockGetter level, BlockPos pos) {
      return this.block().isFertile(self(), level, pos);
   }

   default boolean isPortalFrame(BlockGetter level, BlockPos pos) {
      return this.block().isPortalFrame(self(), level, pos);
   }

   default int getExpDrop(LevelAccessor level, BlockPos pos, @Nullable BlockEntity blockEntity, @Nullable Entity breaker, ItemStack tool) {
      return this.block().getExpDrop(self(), level, pos, blockEntity, breaker, tool);
   }

   default boolean shouldCheckWeakPower(SignalGetter level, BlockPos pos, Direction side) {
      return this.block().shouldCheckWeakPower(self(), level, pos, side);
   }

   @Nullable
   default Integer getBeaconColorMultiplier(LevelReader level, BlockPos pos, BlockPos beacon) {
      return this.block().getBeaconColorMultiplier(self(), level, pos, beacon);
   }

   default BlockState getStateAtViewpoint(BlockGetter level, BlockPos pos, Vec3 viewpoint) {
      return this.block().getStateAtViewpoint(self(), level, pos, viewpoint);
   }

   default boolean isSlimeBlock() {
      return this.block().isSlimeBlock(self());
   }

   default boolean isStickyBlock() {
      return this.block().isStickyBlock(self());
   }

   default boolean isFireSource(LevelReader level, BlockPos pos, Direction side) {
      return this.block().isFireSource(self(), level, pos, side);
   }

   default boolean isBurning(BlockGetter level, BlockPos pos) {
      return this.block().isBurning(self(), level, pos);
   }

   @Nullable
   default PathType getBlockPathType(BlockGetter level, BlockPos pos, @Nullable Mob mob) {
      return this.block().getBlockPathType(self(), level, pos, mob);
   }

   @Nullable
   default PathType getAdjacentBlockPathType(BlockGetter level, BlockPos pos, @Nullable Mob mob, PathType originalType) {
      return this.block().getAdjacentBlockPathType(self(), level, pos, mob, originalType);
   }

   default void onBlockExploded(ServerLevel level, BlockPos pos, Explosion explosion) {
      this.block().onBlockExploded(self(), level, pos, explosion);
   }

   default boolean collisionExtendsVertically(BlockGetter level, BlockPos pos, Entity collidingEntity) {
      return this.block().collisionExtendsVertically(self(), level, pos, collidingEntity);
   }

   default boolean shouldDisplayFluidOverlay(BlockAndTintGetter level, BlockPos pos, FluidState fluidState) {
      return this.block().shouldDisplayFluidOverlay(self(), level, pos, fluidState);
   }

   default boolean isScaffolding(LivingEntity entity) {
      return this.block().isScaffolding(self(), entity.level(), entity.blockPosition(), entity);
   }

   default boolean canRedstoneConnectTo(BlockGetter level, BlockPos pos, @Nullable Direction direction) {
      return this.block().canConnectRedstone(self(), level, pos, direction);
   }

   default void onBlockStateChange(LevelReader level, BlockPos pos, BlockState oldState) {
      this.block().onBlockStateChange(level, pos, oldState, self());
   }

   default boolean canBeHydrated(BlockGetter getter, BlockPos pos, FluidState fluid, BlockPos fluidPos) {
      return this.block().canBeHydrated(self(), getter, pos, fluid, fluidPos);
   }

   default BlockState getAppearance(BlockAndTintGetter level, BlockPos pos, Direction side, @Nullable BlockState queryState, @Nullable BlockPos queryPos) {
      return this.block().getAppearance(self(), level, pos, side, queryState, queryPos);
   }

   default boolean isEmpty() {
      return this.block().isEmpty(self());
   }

   default BubbleColumnDirection getBubbleColumnDirection() {
      return this.block().getBubbleColumnDirection(self());
   }

   default boolean shouldHideAdjacentFluidFace(Direction selfFace, FluidState adjacentFluid) {
      return this.block().shouldHideAdjacentFluidFace(self(), selfFace, adjacentFluid);
   }
}
