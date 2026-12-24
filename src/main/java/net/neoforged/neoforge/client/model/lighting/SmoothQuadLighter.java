package net.neoforged.neoforge.client.model.lighting;

public class SmoothQuadLighter extends net.neoforged.neoforge.client.model.lighting.QuadLighter {
   private static final net.minecraft.core.Direction[] SIDES = null;
   private net.minecraft.core.BlockPos.MutableBlockPos pos;
   private boolean[][][] t;
   private int[][][] s;
   private int[][][] b;
   private float[][][][] skyLight;
   private float[][][][] blockLight;
   private float[][][] ao;
   public SmoothQuadLighter(net.minecraft.client.color.block.BlockColors p0) {
      super((net.minecraft.client.color.block.BlockColors)null);
      this.pos = null;
      this.t = null;
      this.s = null;
      this.b = null;
      this.skyLight = null;
      this.blockLight = null;
      this.ao = null;
   }
   protected void computeLightingAt(net.minecraft.world.level.BlockAndTintGetter p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
   }
   protected float calculateBrightness(float[] p0) {
      return 0.0F;
   }
   protected int calculateLightmap(float[] p0, byte[] p1) {
      return 0;
   }
   private float combine(int p0, int p1, int p2, int p3, boolean p4, boolean p5, boolean p6, boolean p7) {
      return 0.0F;
   }
   protected float calcLightmap(float[][][][] p0, float p1, float p2, float p3) {
      return 0.0F;
   }
}
