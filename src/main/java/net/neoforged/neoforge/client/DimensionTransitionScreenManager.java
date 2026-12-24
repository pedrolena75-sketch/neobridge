package net.neoforged.neoforge.client;

public class DimensionTransitionScreenManager {
   private static final java.util.Map<com.mojang.datafixers.util.Pair<net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level>, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level>>, net.neoforged.neoforge.client.DimensionTransitionScreenManager.ReceivingLevelScreenFactory> conditionalDimensionEffects = null;
   private static final java.util.Map<net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level>, net.neoforged.neoforge.client.DimensionTransitionScreenManager.ReceivingLevelScreenFactory> toDimensionTransitions = null;
   private static final java.util.Map<net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level>, net.neoforged.neoforge.client.DimensionTransitionScreenManager.ReceivingLevelScreenFactory> fromDimensionTransitions = null;
   public DimensionTransitionScreenManager() {
   }
   static void init() {
   }
   public static net.neoforged.neoforge.client.DimensionTransitionScreenManager.ReceivingLevelScreenFactory getScreenFromLevel(net.minecraft.world.level.Level p0, net.minecraft.world.level.Level p1) {
      return (net.neoforged.neoforge.client.DimensionTransitionScreenManager.ReceivingLevelScreenFactory)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.DimensionTransitionScreenManager.ReceivingLevelScreenFactory.class, null, DimensionTransitionScreenManager.class, "net/neoforged/neoforge/client/DimensionTransitionScreenManager", "getScreenFromLevel");
   }
   public static net.neoforged.neoforge.client.DimensionTransitionScreenManager.ReceivingLevelScreenFactory getScreen(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> p0, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> p1) {
      return (net.neoforged.neoforge.client.DimensionTransitionScreenManager.ReceivingLevelScreenFactory)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.DimensionTransitionScreenManager.ReceivingLevelScreenFactory.class, null, DimensionTransitionScreenManager.class, "net/neoforged/neoforge/client/DimensionTransitionScreenManager", "getScreen");
   }

   public interface ReceivingLevelScreenFactory {
      public abstract net.minecraft.client.gui.screens.ReceivingLevelScreen create(java.util.function.BooleanSupplier p0, net.minecraft.client.gui.screens.ReceivingLevelScreen.Reason p1);
   }
}
