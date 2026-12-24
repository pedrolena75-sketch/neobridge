package net.neoforged.neoforge.client.model.lighting;

public class LightPipelineAwareModelBlockRenderer extends net.minecraft.client.renderer.block.ModelBlockRenderer {
   private static final net.minecraft.core.Direction[] SIDES = null;
   private java.lang.ThreadLocal<net.neoforged.neoforge.client.model.lighting.QuadLighter> flatLighter;
   private java.lang.ThreadLocal<net.neoforged.neoforge.client.model.lighting.QuadLighter> smoothLighter;
   public LightPipelineAwareModelBlockRenderer(net.minecraft.client.color.block.BlockColors p0) {
      super((net.minecraft.client.color.block.BlockColors)null);
      this.flatLighter = null;
      this.smoothLighter = null;
   }
   public void tesselateWithoutAO(net.minecraft.world.level.BlockAndTintGetter p0, net.minecraft.client.resources.model.BakedModel p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.core.BlockPos p3, com.mojang.blaze3d.vertex.PoseStack p4, com.mojang.blaze3d.vertex.VertexConsumer p5, boolean p6, net.minecraft.util.RandomSource p7, long p8, int p9, net.neoforged.neoforge.client.model.data.ModelData p10, net.minecraft.client.renderer.RenderType p11) {
   }
   public void tesselateWithAO(net.minecraft.world.level.BlockAndTintGetter p0, net.minecraft.client.resources.model.BakedModel p1, net.minecraft.world.level.block.state.BlockState p2, net.minecraft.core.BlockPos p3, com.mojang.blaze3d.vertex.PoseStack p4, com.mojang.blaze3d.vertex.VertexConsumer p5, boolean p6, net.minecraft.util.RandomSource p7, long p8, int p9, net.neoforged.neoforge.client.model.data.ModelData p10, net.minecraft.client.renderer.RenderType p11) {
   }
   public static boolean render(com.mojang.blaze3d.vertex.VertexConsumer p0, net.neoforged.neoforge.client.model.lighting.QuadLighter p1, net.minecraft.world.level.BlockAndTintGetter p2, net.minecraft.client.resources.model.BakedModel p3, net.minecraft.world.level.block.state.BlockState p4, net.minecraft.core.BlockPos p5, com.mojang.blaze3d.vertex.PoseStack p6, boolean p7, net.minecraft.util.RandomSource p8, long p9, int p10, net.neoforged.neoforge.client.model.data.ModelData p11, net.minecraft.client.renderer.RenderType p12) {
      return false;
   }
   public net.neoforged.neoforge.client.model.lighting.QuadLighter getQuadLighter(boolean p0) {
      return (net.neoforged.neoforge.client.model.lighting.QuadLighter)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.model.lighting.QuadLighter.class, this, LightPipelineAwareModelBlockRenderer.class, "net/neoforged/neoforge/client/model/lighting/LightPipelineAwareModelBlockRenderer", "getQuadLighter");
   }
}
