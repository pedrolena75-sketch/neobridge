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
   /** O padrao antigo do RegisterClientExtensionsEvent: o mod entrega um IClientBlockExtensions. */
   default void initializeClient(java.util.function.Consumer<?> consumer) {
   }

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
      return level.isClientSide ? level.setBlock(pos, fluid.createLegacyBlock(), 11) : level.removeBlock(pos, false);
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
      return this.self().getCloneItemStack(level, pos, state);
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
      this.self().wasExploded(level, pos, explosion);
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

   default boolean hasDynamicLightEmission(BlockState state) {
      return false;
   }

   default boolean makesOpenTrapdoorAboveClimbable(BlockState state, LevelReader level, BlockPos pos, BlockState trapdoorState) {
      return state.getBlock() instanceof net.minecraft.world.level.block.LadderBlock
         && state.getValue(net.minecraft.world.level.block.LadderBlock.FACING)
            == trapdoorState.getValue(net.minecraft.world.level.block.TrapDoorBlock.FACING);
   }

   default boolean isBurning(BlockState state, BlockGetter level, BlockPos pos) {
      return state.is(Blocks.FIRE) || state.is(Blocks.LAVA);
   }

   default void onDestroyedByPushReaction(BlockState state, Level level, BlockPos pos, Direction pushDirection, FluidState fluid) {
      level.setBlock(pos, Blocks.AIR.defaultBlockState(), 18);
      level.gameEvent(net.minecraft.world.level.gameevent.GameEvent.BLOCK_DESTROY, pos, net.minecraft.world.level.gameevent.GameEvent.Context.of(state));
   }

   default boolean isBed(BlockState state, BlockGetter level, BlockPos pos, LivingEntity sleeper) {
      return state.getBlock() instanceof net.minecraft.world.level.block.BedBlock;
   }

   default java.util.Optional<net.minecraft.server.level.ServerPlayer.RespawnPosAngle> getRespawnPosition(
      BlockState state, net.minecraft.world.entity.EntityType<?> type, LevelReader levelReader, BlockPos pos, float orientation
   ) {
      if (!this.isBed(state, levelReader, pos, null) || !(levelReader instanceof Level level) || !net.minecraft.world.level.block.BedBlock.canSetSpawn(level)) {
         return java.util.Optional.empty();
      }

      return net.minecraft.world.level.block.BedBlock.findStandUpPosition(type, levelReader, pos, this.getBedDirection(state, levelReader, pos), orientation)
         .map(p -> {
            net.minecraft.world.phys.Vec3 look = net.minecraft.world.phys.Vec3.atBottomCenterOf(pos).subtract(p).normalize();
            return new net.minecraft.server.level.ServerPlayer.RespawnPosAngle(
               p, (float)net.minecraft.util.Mth.wrapDegrees(net.minecraft.util.Mth.atan2(look.z, look.x) * 180.0F / (float)Math.PI - 90.0)
            );
         });
   }

   default void setBedOccupied(BlockState state, Level level, BlockPos pos, LivingEntity sleeper, boolean occupied) {
      level.setBlock(pos, state.setValue(net.minecraft.world.level.block.BedBlock.OCCUPIED, occupied), 3);
   }

   default Direction getBedDirection(BlockState state, LevelReader level, BlockPos pos) {
      return state.getValue(net.minecraft.world.level.block.HorizontalDirectionalBlock.FACING);
   }

   default net.neoforged.neoforge.common.util.TriState canSustainPlant(
      BlockState state, BlockGetter level, BlockPos soilPosition, Direction facing, BlockState plant
   ) {
      return net.neoforged.neoforge.common.util.TriState.DEFAULT;
   }

   default boolean onTreeGrow(
      BlockState state,
      LevelReader level,
      java.util.function.BiConsumer<BlockPos, BlockState> placeFunction,
      net.minecraft.util.RandomSource randomSource,
      BlockPos pos,
      net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration config
   ) {
      return false;
   }

   default boolean isFertile(BlockState state, BlockGetter level, BlockPos pos) {
      return state.is(Blocks.FARMLAND) && state.getValue(net.minecraft.world.level.block.FarmBlock.MOISTURE) > 0;
   }

   default boolean isPortalFrame(BlockState state, BlockGetter level, BlockPos pos) {
      return state.is(Blocks.OBSIDIAN);
   }

   default int getExpDrop(
      BlockState state,
      LevelAccessor level,
      BlockPos pos,
      net.minecraft.world.level.block.entity.BlockEntity blockEntity,
      Entity breaker,
      ItemStack tool
   ) {
      return 0;
   }

   default Integer getBeaconColorMultiplier(BlockState state, LevelReader level, BlockPos pos, BlockPos beaconPos) {
      return this instanceof net.minecraft.world.level.block.BeaconBeamBlock beam ? beam.getColor().getTextureDiffuseColor() : null;
   }

   default BlockState getStateAtViewpoint(BlockState state, BlockGetter level, BlockPos pos, net.minecraft.world.phys.Vec3 viewpoint) {
      return state;
   }

   default net.minecraft.world.level.pathfinder.PathType getBlockPathType(
      BlockState state, BlockGetter level, BlockPos pos, net.minecraft.world.entity.Mob mob
   ) {
      return state.is(Blocks.LAVA)
         ? net.minecraft.world.level.pathfinder.PathType.LAVA
         : this.isBurning(state, level, pos) ? net.minecraft.world.level.pathfinder.PathType.DAMAGE_FIRE : null;
   }

   default net.minecraft.world.level.pathfinder.PathType getAdjacentBlockPathType(
      BlockState state,
      BlockGetter level,
      BlockPos pos,
      net.minecraft.world.entity.Mob mob,
      net.minecraft.world.level.pathfinder.PathType originalType
   ) {
      return state.is(Blocks.SWEET_BERRY_BUSH) || state.is(Blocks.CACTUS)
         ? net.minecraft.world.level.pathfinder.PathType.DANGER_OTHER
         : this.isBurning(state, level, pos) ? net.minecraft.world.level.pathfinder.PathType.DANGER_FIRE : null;
   }

   default boolean isSlimeBlock(BlockState state) {
      return state.is(Blocks.SLIME_BLOCK);
   }

   default boolean isStickyBlock(BlockState state) {
      return state.is(Blocks.SLIME_BLOCK) || state.is(Blocks.HONEY_BLOCK);
   }

   default boolean isFireSource(BlockState state, LevelReader level, BlockPos pos, Direction direction) {
      return direction == Direction.UP && state.is(level.dimensionType().infiniburn());
   }

   default boolean collisionExtendsVertically(BlockState state, BlockGetter level, BlockPos pos, Entity collidingEntity) {
      return state.is(BlockTags.FENCES) || state.is(BlockTags.WALLS) || state.getBlock() instanceof net.minecraft.world.level.block.FenceGateBlock;
   }

   default boolean shouldDisplayFluidOverlay(BlockState state, net.minecraft.world.level.BlockAndTintGetter level, BlockPos pos, FluidState fluidState) {
      return state.getBlock() instanceof net.minecraft.world.level.block.HalfTransparentBlock
         || state.getBlock() instanceof net.minecraft.world.level.block.LeavesBlock;
   }

   default boolean isScaffolding(BlockState state, LevelReader level, BlockPos pos, LivingEntity entity) {
      return state.is(Blocks.SCAFFOLDING);
   }

   /** As regras do fio de redstone do vanilla; direction a null e a pergunta por cima ou por baixo. */
   default boolean canConnectRedstone(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
      if (state.is(Blocks.REDSTONE_WIRE)) {
         return true;
      }

      if (state.is(Blocks.REPEATER)) {
         return direction != null && direction.getAxis() == state.getValue(net.minecraft.world.level.block.RepeaterBlock.FACING).getAxis();
      }

      return state.is(Blocks.OBSERVER)
         ? direction == state.getValue(net.minecraft.world.level.block.ObserverBlock.FACING)
         : direction != null && state.isSignalSource();
   }

   default void onBlockStateChange(LevelReader level, BlockPos pos, BlockState oldState, BlockState newState) {
   }

   default boolean canBeHydrated(BlockState state, BlockGetter getter, BlockPos pos, FluidState fluid, BlockPos fluidPos) {
      return fluid.is(net.minecraft.tags.FluidTags.WATER);
   }

   default net.minecraft.world.level.material.MapColor getMapColor(
      BlockState state, BlockGetter level, BlockPos pos, net.minecraft.world.level.material.MapColor defaultColor
   ) {
      return defaultColor;
   }

   default BlockState getAppearance(
      BlockState state, net.minecraft.world.level.BlockAndTintGetter level, BlockPos pos, Direction side, BlockState queryState, BlockPos queryPos
   ) {
      return state;
   }

   default net.minecraft.world.level.material.PushReaction getPistonPushReaction(BlockState state) {
      return null;
   }

   default boolean isEmpty(BlockState state) {
      return state.is(Blocks.AIR) || state.is(Blocks.CAVE_AIR) || state.is(Blocks.VOID_AIR);
   }

   default net.neoforged.neoforge.common.enums.BubbleColumnDirection getBubbleColumnDirection(BlockState state) {
      return state.is(Blocks.SOUL_SAND)
         ? net.neoforged.neoforge.common.enums.BubbleColumnDirection.UPWARD
         : state.is(Blocks.MAGMA_BLOCK)
            ? net.neoforged.neoforge.common.enums.BubbleColumnDirection.DOWNWARD
            : net.neoforged.neoforge.common.enums.BubbleColumnDirection.NONE;
   }
}
