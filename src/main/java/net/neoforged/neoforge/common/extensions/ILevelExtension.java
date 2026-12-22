package net.neoforged.neoforge.common.extensions;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.ICapabilityInvalidationListener;
import net.neoforged.neoforge.client.model.data.ModelDataManager;
import net.neoforged.neoforge.common.world.AuxiliaryLightManager;

public interface ILevelExtension {
   private Level self() {
      return (Level)this;
   }

   default <T, C> T getCapability(BlockCapability<T, C> cap, BlockPos pos, C context) {
      return cap.getCapability(this.self(), pos, null, null, context);
   }

   default <T, C> T getCapability(BlockCapability<T, C> cap, BlockPos pos, BlockState state, BlockEntity blockEntity, C context) {
      return cap.getCapability(this.self(), pos, state, blockEntity, context);
   }

   default <T> T getCapability(BlockCapability<T, Void> cap, BlockPos pos) {
      return cap.getCapability(this.self(), pos, null, null, null);
   }

   default void invalidateCapabilities(BlockPos pos) {
   }

   default void invalidateCapabilities(ChunkPos pos) {
   }

   default void registerCapabilityListener(BlockPos pos, ICapabilityInvalidationListener listener) {
   }

   default double getMaxEntityRadius() {
      return 2.0;
   }

   default double increaseMaxEntityRadius(double value) {
      return 2.0;
   }

   default boolean isAreaLoaded(BlockPos center, int range) {
      return this.self().hasChunksAt(center.offset(-range, -range, -range), center.offset(range, range, range));
   }

   /** Parte final de Level.setBlock (o NeoForge extraiu-a para este metodo). */
   default void markAndNotifyBlock(BlockPos pos, LevelChunk chunk, BlockState oldState, BlockState newState, int flags, int recursionLeft) {
      Level level = this.self();
      if ((flags & 2) != 0 && (!level.isClientSide || (flags & 4) == 0)) {
         level.sendBlockUpdated(pos, oldState, newState, flags);
      }

      if ((flags & 1) != 0) {
         level.blockUpdated(pos, oldState.getBlock());
         if (!level.isClientSide && newState.hasAnalogOutputSignal()) {
            level.updateNeighbourForOutputSignal(pos, newState.getBlock());
         }
      }

      if ((flags & 16) == 0 && recursionLeft > 0) {
         int i = flags & -34;
         oldState.updateIndirectNeighbourShapes(level, pos, i, recursionLeft - 1);
         newState.updateNeighbourShapes(level, pos, i, recursionLeft - 1);
         newState.updateIndirectNeighbourShapes(level, pos, i, recursionLeft - 1);
      }

      level.onBlockStateChange(pos, oldState, newState);
   }

   default Component getDescription() {
      return Component.literal(this.self().dimension().location().toString());
   }

   default AuxiliaryLightManager getAuxLightManager(BlockPos pos) {
      return null;
   }

   default AuxiliaryLightManager getAuxLightManager(ChunkPos pos) {
      return null;
   }

   /** O gestor dos dados dos modelos dinamicos. Sempre o mesmo, porque o NeoBridge nao segue esses dados. */
   default ModelDataManager getModelDataManager() {
      return ModelDataManager.EMPTY_MANAGER;
   }

   default float getDayTimeFraction() {
      return 0.0F;
   }

   default float getDayTimePerTick() {
      return 1.0F;
   }

   default void setDayTimeFraction(float dayTimeFraction) {
   }

   default void setDayTimePerTick(float dayTimePerTick) {
   }
}
