package net.neoforged.neoforge.client;

public final class NamedRenderTypeManager {
   private static com.google.common.collect.ImmutableMap<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.client.RenderTypeGroup> RENDER_TYPES;
   private NamedRenderTypeManager() {
   }
   public static net.neoforged.neoforge.client.RenderTypeGroup get(net.minecraft.resources.ResourceLocation p0) {
      return (net.neoforged.neoforge.client.RenderTypeGroup)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.RenderTypeGroup.class, null, NamedRenderTypeManager.class, "net/neoforged/neoforge/client/NamedRenderTypeManager", "get");
   }
   public static void init() {
   }
   private static void preRegisterVanillaRenderTypes(java.util.Map<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.client.RenderTypeGroup> p0) {
   }
}
