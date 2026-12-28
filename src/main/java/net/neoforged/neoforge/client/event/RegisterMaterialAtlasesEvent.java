package net.neoforged.neoforge.client.event;

public class RegisterMaterialAtlasesEvent extends net.neoforged.bus.api.Event implements net.neoforged.fml.event.IModBusEvent {
   private java.util.Map<net.minecraft.resources.ResourceLocation, net.minecraft.resources.ResourceLocation> atlases;
   public RegisterMaterialAtlasesEvent(java.util.Map<net.minecraft.resources.ResourceLocation, net.minecraft.resources.ResourceLocation> p0) {
      this.atlases = p0;
   }
   public void register(net.minecraft.resources.ResourceLocation p0, net.minecraft.resources.ResourceLocation p1) {
      if (this.atlases.putIfAbsent(p0, p1) != null) {
         throw new IllegalStateException("Atlas registado duas vezes: " + p0);
      }
   }
}
