package net.neoforged.neoforge.client;

public final class EntitySpectatorShaderManager {
   private static java.util.Map<net.minecraft.world.entity.EntityType<?>, net.minecraft.resources.ResourceLocation> SHADERS;
   private EntitySpectatorShaderManager() {
   }
   public static net.minecraft.resources.ResourceLocation get(net.minecraft.world.entity.EntityType<?> p0) {
      return (net.minecraft.resources.ResourceLocation)dev.neobridge.runtime.LateLink.stub(net.minecraft.resources.ResourceLocation.class, null, EntitySpectatorShaderManager.class, "net/neoforged/neoforge/client/EntitySpectatorShaderManager", "get");
   }
   public static void init() {
   }
}
