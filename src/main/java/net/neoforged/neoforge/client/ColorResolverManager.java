package net.neoforged.neoforge.client;

public final class ColorResolverManager {
   private static com.google.common.collect.ImmutableList<net.minecraft.world.level.ColorResolver> colorResolvers;
   private ColorResolverManager() {
   }
   public static void init() {
   }
   public static com.google.common.collect.ImmutableList<net.minecraft.world.level.ColorResolver> getRegisteredResolvers() {
      return (com.google.common.collect.ImmutableList<net.minecraft.world.level.ColorResolver>)dev.neobridge.runtime.LateLink.stub(com.google.common.collect.ImmutableList.class, null, ColorResolverManager.class, "net/neoforged/neoforge/client/ColorResolverManager", "getRegisteredResolvers");
   }
   public static void registerBlockTintCaches(net.minecraft.client.multiplayer.ClientLevel p0, java.util.Map<net.minecraft.world.level.ColorResolver, net.minecraft.client.color.block.BlockTintCache> p1) {
   }
}
