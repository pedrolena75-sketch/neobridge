package net.neoforged.neoforge.client.event;

public class RegisterJsonAnimationTypesEvent extends net.neoforged.bus.api.Event implements net.neoforged.fml.event.IModBusEvent {
   private com.google.common.collect.ImmutableMap.Builder<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.client.entity.animation.AnimationTarget> targets;
   private com.google.common.collect.ImmutableMap.Builder<net.minecraft.resources.ResourceLocation, net.minecraft.client.animation.AnimationChannel.Interpolation> interpolations;
   private java.util.Map<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.client.entity.animation.AnimationTarget> registeredTargets;
   private java.util.Map<net.minecraft.resources.ResourceLocation, net.minecraft.client.animation.AnimationChannel.Interpolation> registeredInterpolations;
   public RegisterJsonAnimationTypesEvent(com.google.common.collect.ImmutableMap.Builder<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.client.entity.animation.AnimationTarget> p0, com.google.common.collect.ImmutableMap.Builder<net.minecraft.resources.ResourceLocation, net.minecraft.client.animation.AnimationChannel.Interpolation> p1) {
      this.targets = p0;
      this.interpolations = p1;
      this.registeredTargets = new java.util.HashMap<>();
      this.registeredInterpolations = new java.util.HashMap<>();
   }
   public void registerTarget(net.minecraft.resources.ResourceLocation p0, net.neoforged.neoforge.client.entity.animation.AnimationTarget p1) {
      checkDuplicate("alvo", p0, this.registeredTargets, p1);
      this.targets.put(p0, p1);
   }
   public void registerInterpolation(net.minecraft.resources.ResourceLocation p0, net.minecraft.client.animation.AnimationChannel.Interpolation p1) {
      checkDuplicate("interpolacao", p0, this.registeredInterpolations, p1);
      this.interpolations.put(p0, p1);
   }
   private static <T> void checkDuplicate(java.lang.String p0, net.minecraft.resources.ResourceLocation p1, java.util.Map<net.minecraft.resources.ResourceLocation, T> p2, T p3) {
      if (p2.putIfAbsent(p1, p3) != null) {
         throw new IllegalStateException("Ja ha " + p0 + " com o nome " + p1);
      }
   }
}
