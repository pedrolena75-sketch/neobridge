package net.neoforged.neoforge.client.event;

public class RegisterNamedRenderTypesEvent extends net.neoforged.bus.api.Event implements net.neoforged.fml.event.IModBusEvent {
   private java.util.Map<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.client.RenderTypeGroup> renderTypes;
   public RegisterNamedRenderTypesEvent(java.util.Map<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.client.RenderTypeGroup> p0) {
      this.renderTypes = p0;
   }
   public void register(net.minecraft.resources.ResourceLocation p0, net.minecraft.client.renderer.RenderType p1, net.minecraft.client.renderer.RenderType p2) {
      this.register(p0, p1, p2, p2);
   }
   public void register(net.minecraft.resources.ResourceLocation p0, net.minecraft.client.renderer.RenderType p1, net.minecraft.client.renderer.RenderType p2, net.minecraft.client.renderer.RenderType p3) {
      this.renderTypes.put(p0, new net.neoforged.neoforge.client.RenderTypeGroup(p1, p2, p3));
   }
}
