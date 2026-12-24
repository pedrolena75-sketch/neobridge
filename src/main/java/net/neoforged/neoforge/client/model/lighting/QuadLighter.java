package net.neoforged.neoforge.client.model.lighting;

public abstract class QuadLighter {
   private static final float[] WHITE = null;
   private net.minecraft.client.color.block.BlockColors colors;
   private int currentHash;
   private net.minecraft.world.level.BlockAndTintGetter level;
   private net.minecraft.core.BlockPos pos;
   private net.minecraft.world.level.block.state.BlockState state;
   private int cachedTintIndex;
   private float[] cachedTintColor;
   private float[] brightness;
   private int[] lightmap;
   private float[][] positions;
   private byte[][] normals;
   private int[] packedLightmaps;
   private float[] adjustedPosition;
   private org.joml.Vector3f a;
   private org.joml.Vector3f ab;
   private org.joml.Vector3f ac;
   protected QuadLighter(net.minecraft.client.color.block.BlockColors p0) {
      this.colors = p0;
      this.cachedTintColor = null;
      this.brightness = null;
      this.lightmap = null;
      this.positions = null;
      this.normals = null;
      this.packedLightmaps = null;
      this.adjustedPosition = null;
      this.a = null;
      this.ab = null;
      this.ac = null;
   }
   protected abstract void computeLightingAt(net.minecraft.world.level.BlockAndTintGetter p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2);
   protected abstract float calculateBrightness(float[] p0);
   protected abstract int calculateLightmap(float[] p0, byte[] p1);
   public final void setup(net.minecraft.world.level.BlockAndTintGetter p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
   }
   public final void reset() {
   }
   public final void computeLightingForQuad(net.minecraft.client.renderer.block.model.BakedQuad p0) {
   }
   public final void computeLightingForQuad(int[] p0, boolean p1) {
   }
   public final float[] getComputedBrightness() {
      return (float[])dev.neobridge.runtime.LateLink.stub(float[].class, this, QuadLighter.class, "net/neoforged/neoforge/client/model/lighting/QuadLighter", "getComputedBrightness");
   }
   public final int[] getComputedLightmap() {
      return (int[])dev.neobridge.runtime.LateLink.stub(int[].class, this, QuadLighter.class, "net/neoforged/neoforge/client/model/lighting/QuadLighter", "getComputedLightmap");
   }
   public final void process(com.mojang.blaze3d.vertex.VertexConsumer p0, com.mojang.blaze3d.vertex.PoseStack.Pose p1, net.minecraft.client.renderer.block.model.BakedQuad p2, int p3) {
   }
   private float[] getColorFast(int p0) {
      return (float[])dev.neobridge.runtime.LateLink.stub(float[].class, this, QuadLighter.class, "net/neoforged/neoforge/client/model/lighting/QuadLighter", "getColorFast");
   }
   public static float calculateShade(float p0, float p1, float p2, boolean p3) {
      return 0.0F;
   }
}
