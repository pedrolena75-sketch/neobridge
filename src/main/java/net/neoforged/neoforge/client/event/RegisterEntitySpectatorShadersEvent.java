package net.neoforged.neoforge.client.event;

public class RegisterEntitySpectatorShadersEvent extends net.neoforged.bus.api.Event implements net.neoforged.fml.event.IModBusEvent {
   private java.util.Map<net.minecraft.world.entity.EntityType<?>, net.minecraft.resources.ResourceLocation> shaders;
   public RegisterEntitySpectatorShadersEvent(java.util.Map<net.minecraft.world.entity.EntityType<?>, net.minecraft.resources.ResourceLocation> p0) {
      this.shaders = p0;
   }
   public void register(net.minecraft.world.entity.EntityType<?> p0, net.minecraft.resources.ResourceLocation p1) {
   }
}
