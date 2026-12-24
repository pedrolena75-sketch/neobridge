package net.neoforged.neoforge.client.event;

public class RenderNameTagEvent extends net.neoforged.neoforge.event.entity.EntityEvent {
   private net.minecraft.network.chat.Component originalContent;
   private net.minecraft.client.renderer.entity.EntityRenderer<?> entityRenderer;
   private com.mojang.blaze3d.vertex.PoseStack poseStack;
   private net.minecraft.client.renderer.MultiBufferSource multiBufferSource;
   private int packedLight;
   private float partialTick;
   private net.minecraft.network.chat.Component content;
   private net.neoforged.neoforge.common.util.TriState canRender;
   public RenderNameTagEvent(net.minecraft.world.entity.Entity p0, net.minecraft.network.chat.Component p1, net.minecraft.client.renderer.entity.EntityRenderer<?> p2, com.mojang.blaze3d.vertex.PoseStack p3, net.minecraft.client.renderer.MultiBufferSource p4, int p5, float p6) {
      super((net.minecraft.world.entity.Entity)null);
      this.originalContent = p1;
      this.entityRenderer = p2;
      this.poseStack = p3;
      this.multiBufferSource = p4;
      this.packedLight = p5;
      this.partialTick = p6;
   }
   public void setCanRender(net.neoforged.neoforge.common.util.TriState p0) {
      this.canRender = p0;
   }
   public net.neoforged.neoforge.common.util.TriState canRender() {
      return (net.neoforged.neoforge.common.util.TriState)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.util.TriState.class, this, RenderNameTagEvent.class, "net/neoforged/neoforge/client/event/RenderNameTagEvent", "canRender");
   }
   public void setContent(net.minecraft.network.chat.Component p0) {
      this.content = p0;
   }
   public net.minecraft.network.chat.Component getContent() {
      return this.content;
   }
   public net.minecraft.network.chat.Component getOriginalContent() {
      return this.originalContent;
   }
   public net.minecraft.client.renderer.entity.EntityRenderer<?> getEntityRenderer() {
      return this.entityRenderer;
   }
   public com.mojang.blaze3d.vertex.PoseStack getPoseStack() {
      return this.poseStack;
   }
   public net.minecraft.client.renderer.MultiBufferSource getMultiBufferSource() {
      return this.multiBufferSource;
   }
   public int getPackedLight() {
      return this.packedLight;
   }
   public float getPartialTick() {
      return this.partialTick;
   }
}
