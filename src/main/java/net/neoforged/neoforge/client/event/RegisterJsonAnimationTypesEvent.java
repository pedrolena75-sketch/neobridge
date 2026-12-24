package net.neoforged.neoforge.client.event;

public class RegisterJsonAnimationTypesEvent extends net.neoforged.bus.api.Event implements net.neoforged.fml.event.IModBusEvent {
   private com.google.common.collect.ImmutableMap.Builder<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.client.entity.animation.AnimationTarget> targets;
   private com.google.common.collect.ImmutableMap.Builder<net.minecraft.resources.ResourceLocation, net.minecraft.client.animation.AnimationChannel.Interpolation> interpolations;
   private java.util.Map<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.client.entity.animation.AnimationTarget> registeredTargets;
   private java.util.Map<net.minecraft.resources.ResourceLocation, net.minecraft.client.animation.AnimationChannel.Interpolation> registeredInterpolations;
   public RegisterJsonAnimationTypesEvent(com.google.common.collect.ImmutableMap.Builder<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.client.entity.animation.AnimationTarget> p0, com.google.common.collect.ImmutableMap.Builder<net.minecraft.resources.ResourceLocation, net.minecraft.client.animation.AnimationChannel.Interpolation> p1) {
      this.targets = p0;
      this.interpolations = p1;
      this.registeredTargets = null;
      this.registeredInterpolations = null;
   }
   public void registerTarget(net.minecraft.resources.ResourceLocation p0, net.neoforged.neoforge.client.entity.animation.AnimationTarget p1) {
   }
   public void registerInterpolation(net.minecraft.resources.ResourceLocation p0, net.minecraft.client.animation.AnimationChannel.Interpolation p1) {
   }
   private static <T> void checkDuplicate(java.lang.String p0, net.minecraft.resources.ResourceLocation p1, java.util.Map<net.minecraft.resources.ResourceLocation, T> p2, T p3) {
   }
}
