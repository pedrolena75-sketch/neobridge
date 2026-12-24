package net.neoforged.neoforge.client.entity.animation.json;

public final class AnimationLoader extends net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener {
   private static final org.slf4j.Logger LOGGER = null;
   public static final net.neoforged.neoforge.client.entity.animation.json.AnimationLoader INSTANCE = null;
   private java.util.Map<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.client.entity.animation.json.AnimationHolder> animations;
   private java.util.List<net.neoforged.neoforge.client.entity.animation.json.AnimationHolder> strongHolderReferences;
   private AnimationLoader() {
      super((com.google.gson.Gson)null, (java.lang.String)null);
      this.animations = null;
      this.strongHolderReferences = null;
   }
   public net.minecraft.client.animation.AnimationDefinition getAnimation(net.minecraft.resources.ResourceLocation p0) {
      return (net.minecraft.client.animation.AnimationDefinition)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.animation.AnimationDefinition.class, this, AnimationLoader.class, "net/neoforged/neoforge/client/entity/animation/json/AnimationLoader", "getAnimation");
   }
   public net.neoforged.neoforge.client.entity.animation.json.AnimationHolder getAnimationHolder(net.minecraft.resources.ResourceLocation p0) {
      return (net.neoforged.neoforge.client.entity.animation.json.AnimationHolder)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.entity.animation.json.AnimationHolder.class, this, AnimationLoader.class, "net/neoforged/neoforge/client/entity/animation/json/AnimationLoader", "getAnimationHolder");
   }
   protected void apply(java.util.Map<net.minecraft.resources.ResourceLocation, com.google.gson.JsonElement> p0, net.minecraft.server.packs.resources.ResourceManager p1, net.minecraft.util.profiling.ProfilerFiller p2) {
   }
}
