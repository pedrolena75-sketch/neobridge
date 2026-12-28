package net.neoforged.neoforge.common.extensions;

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

      return entity instanceof WitherBoss ? WitherBoss.canDestroy(state) : true;
   }

   default boolean canHarvestBlock(BlockState state, BlockGetter level, BlockPos pos, Player player) {
      return !state.requiresCorrectToolForDrops() || player.hasCorrectToolForDrops(state);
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
      return FlammableBlockRegistry.getDefaultInstance().get(this.self()).getBurnChance();
   }

   default boolean isFlammable(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
      return this.getFlammability(state, level, pos, direction) > 0;
   }

   default int getFireSpreadSpeed(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
      return FlammableBlockRegistry.getDefaultInstance().get(this.self()).getSpreadChance();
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
}
