package net.neoforged.neoforge.client.model.renderable;

public class BakedModelRenderable implements net.neoforged.neoforge.client.model.renderable.IRenderable<net.neoforged.neoforge.client.model.renderable.BakedModelRenderable.Context> {
   private net.minecraft.client.resources.model.BakedModel model;
   private BakedModelRenderable(net.minecraft.client.resources.model.BakedModel p0) {
      this.model = p0;
   }
   public static net.neoforged.neoforge.client.model.renderable.BakedModelRenderable of(net.minecraft.client.resources.model.ModelResourceLocation p0) {
      return null;
   }
   public static net.neoforged.neoforge.client.model.renderable.BakedModelRenderable of(net.minecraft.client.resources.model.BakedModel p0) {
      return null;
   }
   public void render(com.mojang.blaze3d.vertex.PoseStack p0, net.minecraft.client.renderer.MultiBufferSource p1, net.neoforged.neoforge.client.model.renderable.ITextureRenderTypeLookup p2, int p3, int p4, float p5, net.neoforged.neoforge.client.model.renderable.BakedModelRenderable.Context p6) {
   }
   public net.neoforged.neoforge.client.model.renderable.IRenderable<net.minecraft.util.Unit> withContext(net.neoforged.neoforge.client.model.data.ModelData p0) {
      return null;
   }
   public net.neoforged.neoforge.client.model.renderable.IRenderable<net.neoforged.neoforge.client.model.data.ModelData> withModelDataContext() {
      return null;
   }

   public final static class Context {
      private net.minecraft.world.level.block.state.BlockState state;
      private net.minecraft.core.Direction[] faces;
      private net.minecraft.util.RandomSource randomSource;
      private long seed;
      private net.neoforged.neoforge.client.model.data.ModelData data;
      private org.joml.Vector4f tint;
      private static final net.minecraft.core.Direction[] ALL_FACES_AND_NULL = null;
      private static final org.joml.Vector4f WHITE = null;
      public Context(net.neoforged.neoforge.client.model.data.ModelData p0) {
         this.state = null;
         this.faces = null;
         this.randomSource = null;
         this.seed = 0L;
         this.data = p0;
         this.tint = null;
      }
      public Context(net.minecraft.world.level.block.state.BlockState p0, net.minecraft.core.Direction[] p1, net.minecraft.util.RandomSource p2, long p3, net.neoforged.neoforge.client.model.data.ModelData p4, org.joml.Vector4f p5) {
         this.state = p0;
         this.faces = p1;
         this.randomSource = p2;
         this.seed = p3;
         this.data = p4;
         this.tint = p5;
      }
      public final java.lang.String toString() {
         return null;
      }
      public final int hashCode() {
         return 0;
      }
      public final boolean equals(java.lang.Object p0) {
         return false;
      }
      public net.minecraft.world.level.block.state.BlockState state() {
         return null;
      }
      public net.minecraft.core.Direction[] faces() {
         return null;
      }
      public net.minecraft.util.RandomSource randomSource() {
         return null;
      }
      public long seed() {
         return 0L;
      }
      public net.neoforged.neoforge.client.model.data.ModelData data() {
         return null;
      }
      public org.joml.Vector4f tint() {
         return null;
      }
   }
}
