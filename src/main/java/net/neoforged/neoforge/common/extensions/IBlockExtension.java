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
import net.minecraft.world.level.block.BeaconBeamBlock;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.HalfTransparentBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.LadderBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.ObserverBlock;
import net.minecraft.world.level.block.RepeaterBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.enums.BubbleColumnDirection;
import net.neoforged.neoforge.common.util.TriState;
import org.jetbrains.annotations.Nullable;
import net.fabricmc.fabric.api.registry.FlammableBlockRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.common.ItemAbility;

/**
 * Metodos que o NeoForge adiciona a Block. IBlockStateExtension delega para aqui (como no NeoForge), entao blocos de
 * mods que sobrescrevem estes metodos sao respeitados quando outro codigo pergunta ao BlockState.
 */
public interface IBlockExtension {
   private Block self() {
      return (Block)this;
   }

   default SoundType getSoundType(BlockState state, LevelReader level, BlockPos pos, Entity entity) {
      return state.getSoundType();
   }

   default boolean shouldCheckWeakPower(BlockState state, net.minecraft.world.level.SignalGetter level, BlockPos pos, Direction side) {
      return state.isRedstoneConductor(level, pos);
   }

   default float getExplosionResistance(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion) {
      return this.self().getExplosionResistance();
   }

   default boolean onDestroyedByPlayer(BlockState state, Level level, BlockPos pos, Player player, boolean willHarvest, FluidState fluid) {
      this.self().playerWillDestroy(level, pos, state, player);
      return level.setBlock(pos, fluid.createLegacyBlock(), level.isClientSide ? 11 : 3);
   }

   default boolean canEntityDestroy(BlockState state, BlockGetter level, BlockPos pos, Entity entity) {
      if (entity instanceof EnderDragon) {
         return !state.is(BlockTags.DRAGON_IMMUNE);
      }

      return !(entity instanceof WitherBoss || entity instanceof net.minecraft.world.entity.projectile.WitherSkull) || WitherBoss.canDestroy(state);
   }

   default boolean canHarvestBlock(BlockState state, BlockGetter level, BlockPos pos, Player player) {
      return net.neoforged.neoforge.event.EventHooks.doPlayerHarvestCheck(player, state, level, pos);
   }

   default ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
      return state.getCloneItemStack(level, pos, false);
   }

   /** A forma do 1.21.4 (o HitResult saiu, entrou o "com os dados do bloco"). */
   default ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state, boolean includeData, Player player) {
      return this.getCloneItemStack(state, null, level, pos, player);
   }

   default float getFriction(BlockState state, LevelReader level, BlockPos pos, Entity entity) {
      return this.self().getFriction();
   }

   default int getLightEmission(BlockState state, BlockGetter level, BlockPos pos) {
      return state.getLightEmission();
   }

   default boolean isLadder(BlockState state, LevelReader level, BlockPos pos, LivingEntity entity) {
      return state.is(BlockTags.CLIMBABLE);
   }

   default int getFlammability(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
      return FlammableBlockRegistry.getDefaultInstance().get(this.self()).getSpreadChance();
   }

   default boolean isFlammable(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
      return this.getFlammability(state, level, pos, direction) > 0;
   }

   default int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
      return FlammableBlockRegistry.getDefaultInstance().get(this.self()).getBurnChance();
   }

   default void onCaughtFire(BlockState state, Level level, BlockPos pos, Direction direction, LivingEntity igniter) {
   }

   default boolean addLandingEffects(BlockState state1, ServerLevel level, BlockPos pos, BlockState state2, LivingEntity entity, int numberOfParticles) {
      return false;
   }

   default boolean addRunningEffects(BlockState state, Level level, BlockPos pos, Entity entity) {
      return false;
   }

   default void onNeighborChange(BlockState state, LevelReader level, BlockPos pos, BlockPos neighbor) {
   }

   default boolean getWeakChanges(BlockState state, LevelReader level, BlockPos pos) {
      return false;
   }

   default float getEnchantPowerBonus(BlockState state, LevelReader level, BlockPos pos) {
      return state.is(BlockTags.ENCHANTMENT_POWER_PROVIDER) ? 1.0F : 0.0F;
   }

   default BlockState getToolModifiedState(BlockState state, UseOnContext context, ItemAbility itemAbility, boolean simulate) {
      return null;
   }

   default boolean canDropFromExplosion(BlockState state, BlockGetter level, BlockPos pos, Explosion explosion) {
      return this.self().dropFromExplosion(explosion);
   }

   default void onBlockExploded(BlockState state, Level level, BlockPos pos, Explosion explosion) {
      level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
      if (level instanceof net.minecraft.server.level.ServerLevel server) {
         this.self().wasExploded(server, pos, explosion);
      }
   }

   default void onBlockExploded(BlockState state, net.minecraft.server.level.ServerLevel level, BlockPos pos, Explosion explosion) {
      this.onBlockExploded(state, (Level)level, pos, explosion);
   }

   default boolean canStickTo(BlockState state, BlockState other) {
      if (state.is(Blocks.HONEY_BLOCK) && other.is(Blocks.SLIME_BLOCK)) {
         return false;
      }

      return !(state.is(Blocks.SLIME_BLOCK) && other.is(Blocks.HONEY_BLOCK));
   }

   default BlockState rotate(BlockState state, LevelAccessor level, BlockPos pos, Rotation direction) {
      return state.rotate(direction);
   }

   default boolean hidesNeighborFace(BlockGetter level, BlockPos pos, BlockState state, BlockState neighborState, Direction dir) {
      return false;
   }

   default boolean supportsExternalFaceHiding(BlockState state) {
      return true;
   }

   default boolean isConduitFrame(BlockState state, LevelReader level, BlockPos pos, BlockPos conduit) {
      return state.is(Blocks.PRISMARINE) || state.is(Blocks.PRISMARINE_BRICKS) || state.is(Blocks.SEA_LANTERN) || state.is(Blocks.DARK_PRISMARINE);
   }

   // do NeoForge 21.4 (LGPL 2.1), sem alteracoes
   default boolean hasDynamicLightEmission(BlockState state) {
      return false;
   }

   default boolean makesOpenTrapdoorAboveClimbable(BlockState state, LevelReader level, BlockPos pos, BlockState trapdoorState) {
      return state.getBlock() instanceof LadderBlock && state.getValue(LadderBlock.FACING) == trapdoorState.getValue(TrapDoorBlock.FACING);
   }

   default boolean isBurning(BlockState state, BlockGetter level, BlockPos pos) {
      return this == Blocks.FIRE || this == Blocks.LAVA;
   }

   default void onDestroyedByPushReaction(BlockState state, Level level, BlockPos pos, Direction pushDirection, FluidState fluid) {
      level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_CLIENTS);
      level.gameEvent(GameEvent.BLOCK_DESTROY, pos, GameEvent.Context.of(state));
   }

   default boolean isBed(BlockState state, BlockGetter level, BlockPos pos, LivingEntity sleeper) {
      return self() instanceof BedBlock;
   }

   default Optional<ServerPlayer.RespawnPosAngle> getRespawnPosition(BlockState state, EntityType<?> type, LevelReader levelReader, BlockPos pos, float orientation) {
      return Optional.empty();
   }

   default void setBedOccupied(BlockState state, Level level, BlockPos pos, LivingEntity sleeper, boolean occupied) {
      level.setBlock(pos, state.setValue(BedBlock.OCCUPIED, occupied), 3);
   }

   default Direction getBedDirection(BlockState state, LevelReader level, BlockPos pos) {
      return state.getValue(HorizontalDirectionalBlock.FACING);
   }

   default TriState canSustainPlant(BlockState state, BlockGetter level, BlockPos soilPosition, Direction facing, BlockState plant) {
      return TriState.DEFAULT;
   }

   default boolean onTreeGrow(BlockState state, LevelReader level, BiConsumer<BlockPos, BlockState> placeFunction, RandomSource randomSource, BlockPos pos, TreeConfiguration config) {
      return false;
   }

   default boolean isFertile(BlockState state, BlockGetter level, BlockPos pos) {
      if (state.getBlock() instanceof FarmBlock)
         return state.getValue(FarmBlock.MOISTURE) > 0;

      return false;
   }

   default boolean isPortalFrame(BlockState state, BlockGetter level, BlockPos pos) {
      return state.is(Blocks.OBSIDIAN);
   }

   default int getExpDrop(BlockState state, LevelAccessor level, BlockPos pos, @Nullable BlockEntity blockEntity, @Nullable Entity breaker, ItemStack tool) {
      return 0;
   }

   @Nullable
   default Integer getBeaconColorMultiplier(BlockState state, LevelReader level, BlockPos pos, BlockPos beaconPos) {
      if (self() instanceof BeaconBeamBlock)
         return ((BeaconBeamBlock) self()).getColor().getTextureDiffuseColor();
      return null;
   }

   default BlockState getStateAtViewpoint(BlockState state, BlockGetter level, BlockPos pos, Vec3 viewpoint) {
      return state;
   }

   @Nullable
   default PathType getBlockPathType(BlockState state, BlockGetter level, BlockPos pos, @Nullable Mob mob) {
      return state.getBlock() == Blocks.LAVA ? PathType.LAVA : ((IBlockStateExtension)state).isBurning(level, pos) ? PathType.DAMAGE_FIRE : null;
   }

   @Nullable
   default PathType getAdjacentBlockPathType(BlockState state, BlockGetter level, BlockPos pos, @Nullable Mob mob, PathType originalType) {
      if (state.is(Blocks.SWEET_BERRY_BUSH)) return PathType.DANGER_OTHER;
      else if (WalkNodeEvaluator.isBurningBlock(state)) return PathType.DANGER_FIRE;
      else return null;
   }

   default boolean isSlimeBlock(BlockState state) {
      return state.getBlock() == Blocks.SLIME_BLOCK;
   }

   default boolean isStickyBlock(BlockState state) {
      return state.getBlock() == Blocks.SLIME_BLOCK || state.getBlock() == Blocks.HONEY_BLOCK;
   }

   default boolean isFireSource(BlockState state, LevelReader level, BlockPos pos, Direction direction) {
      return state.is(level.dimensionType().infiniburn());
   }

   default boolean collisionExtendsVertically(BlockState state, BlockGetter level, BlockPos pos, Entity collidingEntity) {
      return state.is(BlockTags.FENCES) || state.is(BlockTags.WALLS) || self() instanceof FenceGateBlock;
   }

   default boolean shouldDisplayFluidOverlay(BlockState state, BlockAndTintGetter level, BlockPos pos, FluidState fluidState) {
      return state.getBlock() instanceof HalfTransparentBlock || state.getBlock() instanceof LeavesBlock;
   }

   default boolean isScaffolding(BlockState state, LevelReader level, BlockPos pos, LivingEntity entity) {
      return state.is(Blocks.SCAFFOLDING);
   }

   default boolean canConnectRedstone(BlockState state, BlockGetter level, BlockPos pos, @Nullable Direction direction) {
      if (state.is(Blocks.REDSTONE_WIRE)) {
         return true;
      } else if (state.is(Blocks.REPEATER)) {
         Direction facing = state.getValue(RepeaterBlock.FACING);
         return facing == direction || facing.getOpposite() == direction;
      } else if (state.is(Blocks.OBSERVER)) {
         return direction == state.getValue(ObserverBlock.FACING);
      } else {
         return state.isSignalSource() && direction != null;
      }
   }

   default void onBlockStateChange(LevelReader level, BlockPos pos, BlockState oldState, BlockState newState) {}

   default boolean canBeHydrated(BlockState state, BlockGetter getter, BlockPos pos, FluidState fluid, BlockPos fluidPos) {
      return ((IFluidStateExtension)(Object)fluid).canHydrate(getter, fluidPos, state, pos);
   }

   default MapColor getMapColor(BlockState state, BlockGetter level, BlockPos pos, MapColor defaultColor) {
      return defaultColor;
   }

   default BlockState getAppearance(BlockState state, BlockAndTintGetter level, BlockPos pos, Direction side, @Nullable BlockState queryState, @Nullable BlockPos queryPos) {
      return state;
   }

   @Nullable
   default PushReaction getPistonPushReaction(BlockState state) {
      return null;
   }

   default boolean isEmpty(BlockState state) {
      return state.is(Blocks.AIR) || state.is(Blocks.CAVE_AIR) || state.is(Blocks.VOID_AIR);
   }

   default BubbleColumnDirection getBubbleColumnDirection(BlockState state) {
      if (state.is(Blocks.SOUL_SAND)) {
         return BubbleColumnDirection.UPWARD;
      } else if (state.is(Blocks.MAGMA_BLOCK)) {
         return BubbleColumnDirection.DOWNWARD;
      } else {
         return BubbleColumnDirection.NONE;
      }
   }

   default boolean shouldHideAdjacentFluidFace(BlockState state, Direction selfFace, FluidState adjacentFluid) {
      return state.getFluidState().getType().isSame(adjacentFluid.getType());
   }
}
