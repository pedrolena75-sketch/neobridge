package net.neoforged.neoforge.client.event;

public class RenderItemInFrameEvent extends net.neoforged.bus.api.Event implements net.neoforged.bus.api.ICancellableEvent {
   private net.minecraft.world.item.ItemStack itemStack;
   private net.minecraft.world.entity.decoration.ItemFrame itemFrameEntity;
   private net.minecraft.client.renderer.entity.ItemFrameRenderer<?> renderer;
   private com.mojang.blaze3d.vertex.PoseStack poseStack;
   private net.minecraft.client.renderer.MultiBufferSource multiBufferSource;
   private int packedLight;
   public RenderItemInFrameEvent(net.minecraft.world.entity.decoration.ItemFrame p0, net.minecraft.client.renderer.entity.ItemFrameRenderer<?> p1, com.mojang.blaze3d.vertex.PoseStack p2, net.minecraft.client.renderer.MultiBufferSource p3, int p4) {
      this.itemStack = p0.getItem();
      this.itemFrameEntity = p0;
      this.renderer = p1;
      this.poseStack = p2;
      this.multiBufferSource = p3;
      this.packedLight = p4;
   }
   public net.minecraft.world.item.ItemStack getItemStack() {
      return this.itemStack;
   }
   public net.minecraft.world.entity.decoration.ItemFrame getItemFrameEntity() {
      return this.itemFrameEntity;
   }
   public net.minecraft.client.renderer.entity.ItemFrameRenderer<?> getRenderer() {
      return this.renderer;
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
}
