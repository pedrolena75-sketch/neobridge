package net.neoforged.neoforge.client.model.pipeline;

public class TransformingVertexPipeline extends net.neoforged.neoforge.client.model.pipeline.VertexConsumerWrapper {
   private com.mojang.math.Transformation transformation;
   public TransformingVertexPipeline(com.mojang.blaze3d.vertex.VertexConsumer p0, com.mojang.math.Transformation p1) {
      super((com.mojang.blaze3d.vertex.VertexConsumer)null);
      this.transformation = p1;
   }
   public com.mojang.blaze3d.vertex.VertexConsumer addVertex(float p0, float p1, float p2) {
      return (com.mojang.blaze3d.vertex.VertexConsumer)dev.neobridge.runtime.LateLink.stub(com.mojang.blaze3d.vertex.VertexConsumer.class, this, TransformingVertexPipeline.class, "net/neoforged/neoforge/client/model/pipeline/TransformingVertexPipeline", "addVertex");
   }
   public com.mojang.blaze3d.vertex.VertexConsumer setNormal(float p0, float p1, float p2) {
      return (com.mojang.blaze3d.vertex.VertexConsumer)dev.neobridge.runtime.LateLink.stub(com.mojang.blaze3d.vertex.VertexConsumer.class, this, TransformingVertexPipeline.class, "net/neoforged/neoforge/client/model/pipeline/TransformingVertexPipeline", "setNormal");
   }
}
