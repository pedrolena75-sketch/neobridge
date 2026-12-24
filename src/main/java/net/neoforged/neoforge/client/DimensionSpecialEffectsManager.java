package net.neoforged.neoforge.client;

public final class DimensionSpecialEffectsManager {
   private static com.google.common.collect.ImmutableMap<net.minecraft.resources.ResourceLocation, net.minecraft.client.renderer.DimensionSpecialEffects> EFFECTS;
   private static net.minecraft.client.renderer.DimensionSpecialEffects DEFAULT_EFFECTS;
   private DimensionSpecialEffectsManager() {
   }
   public static net.minecraft.client.renderer.DimensionSpecialEffects getForType(net.minecraft.resources.ResourceLocation p0) {
      return (net.minecraft.client.renderer.DimensionSpecialEffects)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.DimensionSpecialEffects.class, null, DimensionSpecialEffectsManager.class, "net/neoforged/neoforge/client/DimensionSpecialEffectsManager", "getForType");
   }
   public static void init() {
   }
   private static net.minecraft.client.renderer.DimensionSpecialEffects preRegisterVanillaEffects(java.util.Map<net.minecraft.resources.ResourceLocation, net.minecraft.client.renderer.DimensionSpecialEffects> p0) {
      return (net.minecraft.client.renderer.DimensionSpecialEffects)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.DimensionSpecialEffects.class, null, DimensionSpecialEffectsManager.class, "net/neoforged/neoforge/client/DimensionSpecialEffectsManager", "preRegisterVanillaEffects");
   }
}
