package net.neoforged.neoforge.client.model.renderable;

public class BakedModelRenderable implements net.neoforged.neoforge.client.model.renderable.IRenderable<net.neoforged.neoforge.client.model.renderable.BakedModelRenderable.Context> {
   private net.minecraft.client.resources.model.BakedModel model;
   private BakedModelRenderable(net.minecraft.client.resources.model.BakedModel p0) {
      this.model = p0;
   }
   public static net.neoforged.neoforge.client.model.renderable.BakedModelRenderable of(net.minecraft.client.resources.model.ModelResourceLocation p0) {
      return (net.neoforged.neoforge.client.model.renderable.BakedModelRenderable)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.model.renderable.BakedModelRenderable.class, null, BakedModelRenderable.class, "net/neoforged/neoforge/client/model/renderable/BakedModelRenderable", "of");
   }
   public static net.neoforged.neoforge.client.model.renderable.BakedModelRenderable of(net.minecraft.client.resources.model.BakedModel p0) {
      return (net.neoforged.neoforge.client.model.renderable.BakedModelRenderable)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.model.renderable.BakedModelRenderable.class, null, BakedModelRenderable.class, "net/neoforged/neoforge/client/model/renderable/BakedModelRenderable", "of");
   }
   public void render(com.mojang.blaze3d.vertex.PoseStack p0, net.minecraft.client.renderer.MultiBufferSource p1, net.neoforged.neoforge.client.model.renderable.ITextureRenderTypeLookup p2, int p3, int p4, float p5, net.neoforged.neoforge.client.model.renderable.BakedModelRenderable.Context p6) {
   }
   public net.neoforged.neoforge.client.model.renderable.IRenderable<net.minecraft.util.Unit> withContext(net.neoforged.neoforge.client.model.data.ModelData p0) {
      return (net.neoforged.neoforge.client.model.renderable.IRenderable<net.minecraft.util.Unit>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.model.renderable.IRenderable.class, this, BakedModelRenderable.class, "net/neoforged/neoforge/client/model/renderable/BakedModelRenderable", "withContext");
   }
   public net.neoforged.neoforge.client.model.renderable.IRenderable<net.neoforged.neoforge.client.model.data.ModelData> withModelDataContext() {
      return (net.neoforged.neoforge.client.model.renderable.IRenderable<net.neoforged.neoforge.client.model.data.ModelData>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.model.renderable.IRenderable.class, this, BakedModelRenderable.class, "net/neoforged/neoforge/client/model/renderable/BakedModelRenderable", "withModelDataContext");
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
         return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, BakedModelRenderable.Context.class, "net/neoforged/neoforge/client/model/renderable/BakedModelRenderable$Context", "toString");
      }
      public final int hashCode() {
         return 0;
      }
      public final boolean equals(java.lang.Object p0) {
         return false;
      }
      public net.minecraft.world.level.block.state.BlockState state() {
         return (net.minecraft.world.level.block.state.BlockState)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.level.block.state.BlockState.class, this, BakedModelRenderable.Context.class, "net/neoforged/neoforge/client/model/renderable/BakedModelRenderable$Context", "state");
      }
      public net.minecraft.core.Direction[] faces() {
         return (net.minecraft.core.Direction[])dev.neobridge.runtime.LateLink.stub(net.minecraft.core.Direction[].class, this, BakedModelRenderable.Context.class, "net/neoforged/neoforge/client/model/renderable/BakedModelRenderable$Context", "faces");
      }
      public net.minecraft.util.RandomSource randomSource() {
         return (net.minecraft.util.RandomSource)dev.neobridge.runtime.LateLink.stub(net.minecraft.util.RandomSource.class, this, BakedModelRenderable.Context.class, "net/neoforged/neoforge/client/model/renderable/BakedModelRenderable$Context", "randomSource");
      }
      public long seed() {
         return 0L;
      }
      public net.neoforged.neoforge.client.model.data.ModelData data() {
         return (net.neoforged.neoforge.client.model.data.ModelData)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.model.data.ModelData.class, this, BakedModelRenderable.Context.class, "net/neoforged/neoforge/client/model/renderable/BakedModelRenderable$Context", "data");
      }
      public org.joml.Vector4f tint() {
         return (org.joml.Vector4f)dev.neobridge.runtime.LateLink.stub(org.joml.Vector4f.class, this, BakedModelRenderable.Context.class, "net/neoforged/neoforge/client/model/renderable/BakedModelRenderable$Context", "tint");
      }
   }
}
