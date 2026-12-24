package net.neoforged.neoforge.client.event;

public class RegisterRenderBuffersEvent extends net.neoforged.bus.api.Event implements net.neoforged.fml.event.IModBusEvent {
   private java.util.SequencedMap<net.minecraft.client.renderer.RenderType, com.mojang.blaze3d.vertex.ByteBufferBuilder> renderBuffers;
   public RegisterRenderBuffersEvent(java.util.SequencedMap<net.minecraft.client.renderer.RenderType, com.mojang.blaze3d.vertex.ByteBufferBuilder> p0) {
      this.renderBuffers = p0;
   }
   public void registerRenderBuffer(net.minecraft.client.renderer.RenderType p0) {
   }
   public void registerRenderBuffer(net.minecraft.client.renderer.RenderType p0, com.mojang.blaze3d.vertex.ByteBufferBuilder p1) {
   }
}
