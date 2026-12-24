package net.neoforged.neoforge.common.extensions;

public interface IBlockGetterExtension {
   public default net.neoforged.neoforge.common.world.AuxiliaryLightManager getAuxLightManager(net.minecraft.core.BlockPos p0) {
      return null;
   }
   public default net.neoforged.neoforge.common.world.AuxiliaryLightManager getAuxLightManager(net.minecraft.world.level.ChunkPos p0) {
      return null;
   }
   public default net.neoforged.neoforge.client.model.data.ModelData getModelData(net.minecraft.core.BlockPos p0) {
      return null;
   }
}
