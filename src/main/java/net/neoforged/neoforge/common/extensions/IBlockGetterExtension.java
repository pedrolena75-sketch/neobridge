package net.neoforged.neoforge.common.extensions;

public interface IBlockGetterExtension {
   public default net.neoforged.neoforge.common.world.AuxiliaryLightManager getAuxLightManager(net.minecraft.core.BlockPos p0) {
      return (net.neoforged.neoforge.common.world.AuxiliaryLightManager)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.world.AuxiliaryLightManager.class, this, IBlockGetterExtension.class, "net/neoforged/neoforge/common/extensions/IBlockGetterExtension", "getAuxLightManager");
   }
   public default net.neoforged.neoforge.common.world.AuxiliaryLightManager getAuxLightManager(net.minecraft.world.level.ChunkPos p0) {
      return (net.neoforged.neoforge.common.world.AuxiliaryLightManager)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.world.AuxiliaryLightManager.class, this, IBlockGetterExtension.class, "net/neoforged/neoforge/common/extensions/IBlockGetterExtension", "getAuxLightManager");
   }
   public default net.neoforged.neoforge.client.model.data.ModelData getModelData(net.minecraft.core.BlockPos p0) {
      return (net.neoforged.neoforge.client.model.data.ModelData)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.model.data.ModelData.class, this, IBlockGetterExtension.class, "net/neoforged/neoforge/common/extensions/IBlockGetterExtension", "getModelData");
   }
}
