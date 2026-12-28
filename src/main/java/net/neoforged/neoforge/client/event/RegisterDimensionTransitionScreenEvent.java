package net.neoforged.neoforge.client.event;

public class RegisterDimensionTransitionScreenEvent extends net.neoforged.bus.api.Event implements net.neoforged.fml.event.IModBusEvent {
   private java.util.Map<com.mojang.datafixers.util.Pair<net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level>, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level>>, net.neoforged.neoforge.client.DimensionTransitionScreenManager.ReceivingLevelScreenFactory> conditionalDimensionEffects;
   private java.util.Map<net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level>, net.neoforged.neoforge.client.DimensionTransitionScreenManager.ReceivingLevelScreenFactory> toEffects;
   private java.util.Map<net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level>, net.neoforged.neoforge.client.DimensionTransitionScreenManager.ReceivingLevelScreenFactory> fromEffects;
   public RegisterDimensionTransitionScreenEvent(java.util.Map<com.mojang.datafixers.util.Pair<net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level>, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level>>, net.neoforged.neoforge.client.DimensionTransitionScreenManager.ReceivingLevelScreenFactory> p0, java.util.Map<net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level>, net.neoforged.neoforge.client.DimensionTransitionScreenManager.ReceivingLevelScreenFactory> p1, java.util.Map<net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level>, net.neoforged.neoforge.client.DimensionTransitionScreenManager.ReceivingLevelScreenFactory> p2) {
      this.conditionalDimensionEffects = p0;
      this.toEffects = p1;
      this.fromEffects = p2;
   }
   public boolean registerIncomingEffect(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> p0, net.neoforged.neoforge.client.DimensionTransitionScreenManager.ReceivingLevelScreenFactory p1) {
      return this.toEffects.putIfAbsent(p0, p1) == null;
   }
   public boolean registerOutgoingEffect(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> p0, net.neoforged.neoforge.client.DimensionTransitionScreenManager.ReceivingLevelScreenFactory p1) {
      return this.fromEffects.putIfAbsent(p0, p1) == null;
   }
   public boolean registerConditionalEffect(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> p0, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> p1, net.neoforged.neoforge.client.DimensionTransitionScreenManager.ReceivingLevelScreenFactory p2) {
      return this.conditionalDimensionEffects.putIfAbsent(com.mojang.datafixers.util.Pair.of(p0, p1), p2) == null;
   }
}
