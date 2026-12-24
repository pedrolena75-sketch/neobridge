package net.neoforged.neoforge.client.entity.animation.json;

public final class AnimationHolder {
   public static final net.minecraft.client.animation.AnimationDefinition EMPTY_ANIMATION = null;
   private static final org.slf4j.Logger LOGGER = null;
   private net.minecraft.resources.ResourceLocation key;
   private net.minecraft.client.animation.AnimationDefinition value;
   private boolean absentWarned;
   AnimationHolder(net.minecraft.resources.ResourceLocation p0) {
      this.key = p0;
   }
   void unbind() {
   }
   void bind(net.minecraft.client.animation.AnimationDefinition p0) {
   }
   public net.minecraft.resources.ResourceLocation key() {
      return (net.minecraft.resources.ResourceLocation)dev.neobridge.runtime.LateLink.stub(net.minecraft.resources.ResourceLocation.class, this, AnimationHolder.class, "net/neoforged/neoforge/client/entity/animation/json/AnimationHolder", "key");
   }
   public net.minecraft.client.animation.AnimationDefinition get() {
      return (net.minecraft.client.animation.AnimationDefinition)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.animation.AnimationDefinition.class, this, AnimationHolder.class, "net/neoforged/neoforge/client/entity/animation/json/AnimationHolder", "get");
   }
   public net.minecraft.client.animation.AnimationDefinition getOrNull() {
      return (net.minecraft.client.animation.AnimationDefinition)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.animation.AnimationDefinition.class, this, AnimationHolder.class, "net/neoforged/neoforge/client/entity/animation/json/AnimationHolder", "getOrNull");
   }
   public boolean isBound() {
      return false;
   }
}
