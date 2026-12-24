package net.neoforged.neoforge.client.extensions;

public interface IBakedModelExtension {
   public default java.util.List<net.minecraft.client.renderer.block.model.BakedQuad> getQuads(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1, net.minecraft.util.RandomSource p2, net.neoforged.neoforge.client.model.data.ModelData p3, net.minecraft.client.renderer.RenderType p4) {
      return (java.util.List<net.minecraft.client.renderer.block.model.BakedQuad>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, this, IBakedModelExtension.class, "net/neoforged/neoforge/client/extensions/IBakedModelExtension", "getQuads");
   }
   public default net.neoforged.neoforge.common.util.TriState useAmbientOcclusion(net.minecraft.world.level.block.state.BlockState p0, net.neoforged.neoforge.client.model.data.ModelData p1, net.minecraft.client.renderer.RenderType p2) {
      return (net.neoforged.neoforge.common.util.TriState)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.util.TriState.class, this, IBakedModelExtension.class, "net/neoforged/neoforge/client/extensions/IBakedModelExtension", "useAmbientOcclusion");
   }
   public default net.minecraft.client.resources.model.BakedModel applyTransform(net.minecraft.world.item.ItemDisplayContext p0, com.mojang.blaze3d.vertex.PoseStack p1, boolean p2) {
      return (net.minecraft.client.resources.model.BakedModel)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.resources.model.BakedModel.class, this, IBakedModelExtension.class, "net/neoforged/neoforge/client/extensions/IBakedModelExtension", "applyTransform");
   }
   public default net.neoforged.neoforge.client.model.data.ModelData getModelData(net.minecraft.world.level.BlockAndTintGetter p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2, net.neoforged.neoforge.client.model.data.ModelData p3) {
      return (net.neoforged.neoforge.client.model.data.ModelData)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.model.data.ModelData.class, this, IBakedModelExtension.class, "net/neoforged/neoforge/client/extensions/IBakedModelExtension", "getModelData");
   }
   public default net.minecraft.client.renderer.texture.TextureAtlasSprite getParticleIcon(net.neoforged.neoforge.client.model.data.ModelData p0) {
      return (net.minecraft.client.renderer.texture.TextureAtlasSprite)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.texture.TextureAtlasSprite.class, this, IBakedModelExtension.class, "net/neoforged/neoforge/client/extensions/IBakedModelExtension", "getParticleIcon");
   }
   public default net.neoforged.neoforge.client.ChunkRenderTypeSet getRenderTypes(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.util.RandomSource p1, net.neoforged.neoforge.client.model.data.ModelData p2) {
      return (net.neoforged.neoforge.client.ChunkRenderTypeSet)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.ChunkRenderTypeSet.class, this, IBakedModelExtension.class, "net/neoforged/neoforge/client/extensions/IBakedModelExtension", "getRenderTypes");
   }
   public default java.util.List<net.minecraft.client.renderer.RenderType> getRenderTypes(net.minecraft.world.item.ItemStack p0, boolean p1) {
      return (java.util.List<net.minecraft.client.renderer.RenderType>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, this, IBakedModelExtension.class, "net/neoforged/neoforge/client/extensions/IBakedModelExtension", "getRenderTypes");
   }
   public default java.util.List<net.minecraft.client.resources.model.BakedModel> getRenderPasses(net.minecraft.world.item.ItemStack p0, boolean p1) {
      return (java.util.List<net.minecraft.client.resources.model.BakedModel>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, this, IBakedModelExtension.class, "net/neoforged/neoforge/client/extensions/IBakedModelExtension", "getRenderPasses");
   }
}
