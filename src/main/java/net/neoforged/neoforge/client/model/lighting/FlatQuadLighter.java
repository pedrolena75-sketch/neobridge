package net.neoforged.neoforge.client.model.lighting;

public class FlatQuadLighter extends net.neoforged.neoforge.client.model.lighting.QuadLighter {
   private static final net.minecraft.core.Direction[] SIDES = null;
   private static final float MAX_POSITION = 0.0F;
   private static final byte MAX_NORMAL = (byte)0;
   private boolean isFullCube;
   private int[] packedLight;
   public FlatQuadLighter(net.minecraft.client.color.block.BlockColors p0) {
      super((net.minecraft.client.color.block.BlockColors)null);
      this.packedLight = null;
   }
   protected void computeLightingAt(net.minecraft.world.level.BlockAndTintGetter p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.state.BlockState p2) {
   }
   protected float calculateBrightness(float[] p0) {
      return 0.0F;
   }
   protected int calculateLightmap(float[] p0, byte[] p1) {
      return 0;
   }
}
