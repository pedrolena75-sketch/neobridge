package net.neoforged.neoforge.client.event;

public class RegisterRenderBuffersEvent extends net.neoforged.bus.api.Event implements net.neoforged.fml.event.IModBusEvent {
   private java.util.SequencedMap<net.minecraft.client.renderer.RenderType, com.mojang.blaze3d.vertex.ByteBufferBuilder> renderBuffers;
   public RegisterRenderBuffersEvent(java.util.SequencedMap<net.minecraft.client.renderer.RenderType, com.mojang.blaze3d.vertex.ByteBufferBuilder> p0) {
      this.renderBuffers = p0;
   }
   public void registerRenderBuffer(net.minecraft.client.renderer.RenderType p0) {
      this.registerRenderBuffer(p0, new com.mojang.blaze3d.vertex.ByteBufferBuilder(p0.bufferSize()));
   }
   public void registerRenderBuffer(net.minecraft.client.renderer.RenderType p0, com.mojang.blaze3d.vertex.ByteBufferBuilder p1) {
      if (this.renderBuffers.putIfAbsent(p0, p1) != null) {
         throw new IllegalStateException("Buffer registado duas vezes: " + p0);
      }
   }
}
