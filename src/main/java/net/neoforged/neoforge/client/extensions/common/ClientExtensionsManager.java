package net.neoforged.neoforge.client.extensions.common;

public final class ClientExtensionsManager {
   static final java.util.Map<net.minecraft.world.level.block.Block, net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions> BLOCK_EXTENSIONS = null;
   static final java.util.Map<net.minecraft.world.item.Item, net.neoforged.neoforge.client.extensions.common.IClientItemExtensions> ITEM_EXTENSIONS = null;
   static final java.util.Map<net.minecraft.world.effect.MobEffect, net.neoforged.neoforge.client.extensions.common.IClientMobEffectExtensions> MOB_EFFECT_EXTENSIONS = null;
   static final java.util.Map<net.neoforged.neoforge.fluids.FluidType, net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions> FLUID_TYPE_EXTENSIONS = null;
   private static boolean earlyInitialized;
   private static boolean initialized;
   private ClientExtensionsManager() {
   }
   static <T, E> void register(E p0, java.util.Map<T, E> p1, T... p2) {
   }
   public static void earlyInit() {
   }
   public static void init() {
   }
}
