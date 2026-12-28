package net.neoforged.neoforge.client.event;

public class RegisterSpriteSourceTypesEvent extends net.neoforged.bus.api.Event implements net.neoforged.fml.event.IModBusEvent {
   private com.google.common.collect.BiMap<net.minecraft.resources.ResourceLocation, net.minecraft.client.renderer.texture.atlas.SpriteSourceType> types;
   public RegisterSpriteSourceTypesEvent(com.google.common.collect.BiMap<net.minecraft.resources.ResourceLocation, net.minecraft.client.renderer.texture.atlas.SpriteSourceType> p0) {
      this.types = p0;
   }
   public net.minecraft.client.renderer.texture.atlas.SpriteSourceType register(net.minecraft.resources.ResourceLocation p0, com.mojang.serialization.MapCodec<? extends net.minecraft.client.renderer.texture.atlas.SpriteSource> p1) {
      net.minecraft.client.renderer.texture.atlas.SpriteSourceType type = new net.minecraft.client.renderer.texture.atlas.SpriteSourceType(p1);
      this.register(p0, type);
      return type;
   }
   public void register(net.minecraft.resources.ResourceLocation p0, net.minecraft.client.renderer.texture.atlas.SpriteSourceType p1) {
      if (this.types.putIfAbsent(p0, p1) != null) {
         throw new IllegalStateException("Fonte de sprites registada duas vezes: " + p0);
      }
   }
}
