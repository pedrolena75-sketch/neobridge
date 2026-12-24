package net.neoforged.neoforge.client.extensions;

public interface IVertexConsumerExtension {
   public default com.mojang.blaze3d.vertex.VertexConsumer misc(com.mojang.blaze3d.vertex.VertexFormatElement p0, int... p1) {
      return (com.mojang.blaze3d.vertex.VertexConsumer)dev.neobridge.runtime.LateLink.stub(com.mojang.blaze3d.vertex.VertexConsumer.class, this, IVertexConsumerExtension.class, "net/neoforged/neoforge/client/extensions/IVertexConsumerExtension", "misc");
   }
   public default void putBulkData(com.mojang.blaze3d.vertex.PoseStack.Pose p0, net.minecraft.client.renderer.block.model.BakedQuad p1, float p2, float p3, float p4, float p5, int p6, int p7, boolean p8) {
   }
   public default int applyBakedLighting(int p0, java.nio.ByteBuffer p1) {
      return 0;
   }
   public default void applyBakedNormals(org.joml.Vector3f p0, java.nio.ByteBuffer p1, org.joml.Matrix3f p2) {
   }
}
