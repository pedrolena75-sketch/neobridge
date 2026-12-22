package net.neoforged.neoforge.common.extensions;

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
}
