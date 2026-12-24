package net.neoforged.neoforge.client.extensions;

public interface IBakedModelExtension {
   public default java.util.List<net.minecraft.client.renderer.block.model.BakedQuad> getQuads(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction p1, net.minecraft.util.RandomSource p2, net.neoforged.neoforge.client.model.data.ModelData p3, net.minecraft.client.renderer.RenderType p4) {
      return null;
   }
   public default net.neoforged.neoforge.common.util.TriState useAmbientOcclusion(net.minecraft.world.level.block.state.BlockState p0, net.neoforged.neoforge.client.model.data.ModelData p1, net.minecraft.client.renderer.RenderType p2) {
      return null;
   }
   public default net.minecraft.client.resources.model.BakedModel applyTransform(net.minecraft.world.item.ItemDisplayContext p0, com.mojang.blaze3d.vertex.PoseStack p1, boolean p2) {
      return null;
   }
   public default net.neoforged.neoforge.client.model.data.ModelData getModelData(net.minecraft.world.level.BlockAndTintGetter p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2, net.neoforged.neoforge.client.model.data.ModelData p3) {
      return null;
   }
   public default net.minecraft.client.renderer.texture.TextureAtlasSprite getParticleIcon(net.neoforged.neoforge.client.model.data.ModelData p0) {
      return null;
   }
   public default net.neoforged.neoforge.client.ChunkRenderTypeSet getRenderTypes(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.util.RandomSource p1, net.neoforged.neoforge.client.model.data.ModelData p2) {
      return null;
   }
   public default java.util.List<net.minecraft.client.renderer.RenderType> getRenderTypes(net.minecraft.world.item.ItemStack p0, boolean p1) {
      return null;
   }
   public default java.util.List<net.minecraft.client.resources.model.BakedModel> getRenderPasses(net.minecraft.world.item.ItemStack p0, boolean p1) {
      return null;
   }
}
