package net.neoforged.neoforge.common.extensions;

import dev.neobridge.ext.PersistentData;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.client.model.data.ModelData;

public interface IBlockEntityExtension {
   private BlockEntity self() {
      return (BlockEntity)this;
   }

   default CompoundTag getPersistentData() {
      return PersistentData.of(this.self());
   }

   default void onLoad() {
   }

   default void onChunkUnloaded() {
   }

   default void invalidateCapabilities() {
      BlockEntity self = this.self();
      if (self.getLevel() != null) {
         ((ILevelExtension)self.getLevel()).invalidateCapabilities(self.getBlockPos());
      }
   }

   default boolean hasCustomOutlineRendering(net.minecraft.world.entity.player.Player player) {
      return false;
   }

   default ModelData getModelData() {
      return ModelData.EMPTY;
   }

   default void requestModelDataUpdate() {
   }

   default void handleUpdateTag(CompoundTag tag, HolderLookup.Provider lookupProvider) {
      this.self().loadWithComponents(tag, lookupProvider);
   }

   default void onDataPacket(net.minecraft.network.Connection net, net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket pkt, HolderLookup.Provider lookupProvider) {
      CompoundTag tag = pkt.getTag();
      if (!tag.isEmpty()) {
         this.self().loadWithComponents(tag, lookupProvider);
      }
   }
}
