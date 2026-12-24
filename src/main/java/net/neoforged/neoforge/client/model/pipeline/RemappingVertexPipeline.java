package net.neoforged.neoforge.client.model.pipeline;

public class RemappingVertexPipeline implements com.mojang.blaze3d.vertex.VertexConsumer {
   private static final java.util.Set<com.mojang.blaze3d.vertex.VertexFormatElement> KNOWN_ELEMENTS = null;
   private static final int[] EMPTY_INT_ARRAY = null;
   private com.mojang.blaze3d.vertex.VertexConsumer parent;
   private com.mojang.blaze3d.vertex.VertexFormat targetFormat;
   private org.joml.Vector3f position;
   private org.joml.Vector3f normal;
   private int[] color;
   private float[] uv0;
   private int[] uv1;
   private int[] uv2;
   private java.util.Map<com.mojang.blaze3d.vertex.VertexFormatElement, java.lang.Integer> miscElementIds;
   private int[][] misc;
   public RemappingVertexPipeline(com.mojang.blaze3d.vertex.VertexConsumer p0, com.mojang.blaze3d.vertex.VertexFormat p1) {
      this.parent = p0;
      this.targetFormat = p1;
      this.position = null;
      this.normal = null;
      this.color = null;
      this.uv0 = null;
      this.uv1 = null;
      this.uv2 = null;
      this.miscElementIds = null;
      this.misc = null;
   }
   public com.mojang.blaze3d.vertex.VertexConsumer addVertex(float p0, float p1, float p2) {
      return null;
   }
   public com.mojang.blaze3d.vertex.VertexConsumer setNormal(float p0, float p1, float p2) {
      return null;
   }
   public com.mojang.blaze3d.vertex.VertexConsumer setColor(int p0, int p1, int p2, int p3) {
      return null;
   }
   public com.mojang.blaze3d.vertex.VertexConsumer setUv(float p0, float p1) {
      return null;
   }
   public com.mojang.blaze3d.vertex.VertexConsumer setUv1(int p0, int p1) {
      return null;
   }
   public com.mojang.blaze3d.vertex.VertexConsumer setUv2(int p0, int p1) {
      return null;
   }
   public com.mojang.blaze3d.vertex.VertexConsumer misc(com.mojang.blaze3d.vertex.VertexFormatElement p0, int... p1) {
      return null;
   }
   public void endVertex() {
   }
}
