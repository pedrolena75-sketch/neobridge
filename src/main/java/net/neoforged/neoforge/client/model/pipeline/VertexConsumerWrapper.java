package net.neoforged.neoforge.client.model.pipeline;

public abstract class VertexConsumerWrapper implements com.mojang.blaze3d.vertex.VertexConsumer {
   protected com.mojang.blaze3d.vertex.VertexConsumer parent;
   public VertexConsumerWrapper(com.mojang.blaze3d.vertex.VertexConsumer p0) {
      this.parent = p0;
   }
   public com.mojang.blaze3d.vertex.VertexConsumer addVertex(float p0, float p1, float p2) {
      return (com.mojang.blaze3d.vertex.VertexConsumer)dev.neobridge.runtime.LateLink.stub(com.mojang.blaze3d.vertex.VertexConsumer.class, this, VertexConsumerWrapper.class, "net/neoforged/neoforge/client/model/pipeline/VertexConsumerWrapper", "addVertex");
   }
   public com.mojang.blaze3d.vertex.VertexConsumer setColor(int p0, int p1, int p2, int p3) {
      return (com.mojang.blaze3d.vertex.VertexConsumer)dev.neobridge.runtime.LateLink.stub(com.mojang.blaze3d.vertex.VertexConsumer.class, this, VertexConsumerWrapper.class, "net/neoforged/neoforge/client/model/pipeline/VertexConsumerWrapper", "setColor");
   }
   public com.mojang.blaze3d.vertex.VertexConsumer setUv(float p0, float p1) {
      return (com.mojang.blaze3d.vertex.VertexConsumer)dev.neobridge.runtime.LateLink.stub(com.mojang.blaze3d.vertex.VertexConsumer.class, this, VertexConsumerWrapper.class, "net/neoforged/neoforge/client/model/pipeline/VertexConsumerWrapper", "setUv");
   }
   public com.mojang.blaze3d.vertex.VertexConsumer setUv1(int p0, int p1) {
      return (com.mojang.blaze3d.vertex.VertexConsumer)dev.neobridge.runtime.LateLink.stub(com.mojang.blaze3d.vertex.VertexConsumer.class, this, VertexConsumerWrapper.class, "net/neoforged/neoforge/client/model/pipeline/VertexConsumerWrapper", "setUv1");
   }
   public com.mojang.blaze3d.vertex.VertexConsumer setUv2(int p0, int p1) {
      return (com.mojang.blaze3d.vertex.VertexConsumer)dev.neobridge.runtime.LateLink.stub(com.mojang.blaze3d.vertex.VertexConsumer.class, this, VertexConsumerWrapper.class, "net/neoforged/neoforge/client/model/pipeline/VertexConsumerWrapper", "setUv2");
   }
   public com.mojang.blaze3d.vertex.VertexConsumer setNormal(float p0, float p1, float p2) {
      return (com.mojang.blaze3d.vertex.VertexConsumer)dev.neobridge.runtime.LateLink.stub(com.mojang.blaze3d.vertex.VertexConsumer.class, this, VertexConsumerWrapper.class, "net/neoforged/neoforge/client/model/pipeline/VertexConsumerWrapper", "setNormal");
   }
   public com.mojang.blaze3d.vertex.VertexConsumer misc(com.mojang.blaze3d.vertex.VertexFormatElement p0, int... p1) {
      return (com.mojang.blaze3d.vertex.VertexConsumer)dev.neobridge.runtime.LateLink.stub(com.mojang.blaze3d.vertex.VertexConsumer.class, this, VertexConsumerWrapper.class, "net/neoforged/neoforge/client/model/pipeline/VertexConsumerWrapper", "misc");
   }
}
