package net.neoforged.neoforge.client.entity.animation.json;

public final class AnimationTypeManager {
   private static final com.google.common.collect.ImmutableBiMap<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.client.entity.animation.AnimationTarget> DEFAULT_TARGETS = null;
   private static final com.google.common.collect.ImmutableBiMap<net.minecraft.resources.ResourceLocation, net.minecraft.client.animation.AnimationChannel.Interpolation> DEFAULT_INTERPOLATIONS = null;
   private static com.google.common.collect.ImmutableBiMap<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.client.entity.animation.AnimationTarget> TARGETS;
   private static com.google.common.collect.ImmutableMap<net.minecraft.client.animation.AnimationChannel.Target, net.neoforged.neoforge.client.entity.animation.AnimationTarget> TARGETS_BY_CHANNEL_TARGET;
   private static com.google.common.collect.ImmutableMap<net.neoforged.neoforge.client.entity.animation.AnimationTarget, com.mojang.serialization.Codec<net.minecraft.client.animation.Keyframe>> KEYFRAME_CODECS;
   private static com.google.common.collect.ImmutableBiMap<net.minecraft.resources.ResourceLocation, net.minecraft.client.animation.AnimationChannel.Interpolation> INTERPOLATIONS;
   private static java.lang.String TARGET_LIST;
   private static java.lang.String INTERPOLATION_LIST;
   private AnimationTypeManager() {
   }
   public static net.neoforged.neoforge.client.entity.animation.AnimationTarget getTarget(net.minecraft.resources.ResourceLocation p0) {
      return (net.neoforged.neoforge.client.entity.animation.AnimationTarget)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.entity.animation.AnimationTarget.class, null, AnimationTypeManager.class, "net/neoforged/neoforge/client/entity/animation/json/AnimationTypeManager", "getTarget");
   }
   public static net.minecraft.resources.ResourceLocation getTargetName(net.neoforged.neoforge.client.entity.animation.AnimationTarget p0) {
      return (net.minecraft.resources.ResourceLocation)dev.neobridge.runtime.LateLink.stub(net.minecraft.resources.ResourceLocation.class, null, AnimationTypeManager.class, "net/neoforged/neoforge/client/entity/animation/json/AnimationTypeManager", "getTargetName");
   }
   public static net.neoforged.neoforge.client.entity.animation.AnimationTarget getTargetFromChannelTarget(net.minecraft.client.animation.AnimationChannel.Target p0) {
      return (net.neoforged.neoforge.client.entity.animation.AnimationTarget)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.entity.animation.AnimationTarget.class, null, AnimationTypeManager.class, "net/neoforged/neoforge/client/entity/animation/json/AnimationTypeManager", "getTargetFromChannelTarget");
   }
   public static com.mojang.serialization.Codec<net.minecraft.client.animation.Keyframe> getKeyframeCodec(net.neoforged.neoforge.client.entity.animation.AnimationTarget p0) {
      return (com.mojang.serialization.Codec<net.minecraft.client.animation.Keyframe>)dev.neobridge.runtime.LateLink.stub(com.mojang.serialization.Codec.class, null, AnimationTypeManager.class, "net/neoforged/neoforge/client/entity/animation/json/AnimationTypeManager", "getKeyframeCodec");
   }
   public static net.minecraft.client.animation.AnimationChannel.Interpolation getInterpolation(net.minecraft.resources.ResourceLocation p0) {
      return (net.minecraft.client.animation.AnimationChannel.Interpolation)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.animation.AnimationChannel.Interpolation.class, null, AnimationTypeManager.class, "net/neoforged/neoforge/client/entity/animation/json/AnimationTypeManager", "getInterpolation");
   }
   public static net.minecraft.resources.ResourceLocation getInterpolationName(net.minecraft.client.animation.AnimationChannel.Interpolation p0) {
      return (net.minecraft.resources.ResourceLocation)dev.neobridge.runtime.LateLink.stub(net.minecraft.resources.ResourceLocation.class, null, AnimationTypeManager.class, "net/neoforged/neoforge/client/entity/animation/json/AnimationTypeManager", "getInterpolationName");
   }
   public static java.lang.String getTargetList() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, null, AnimationTypeManager.class, "net/neoforged/neoforge/client/entity/animation/json/AnimationTypeManager", "getTargetList");
   }
   public static java.lang.String getInterpolationList() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, null, AnimationTypeManager.class, "net/neoforged/neoforge/client/entity/animation/json/AnimationTypeManager", "getInterpolationList");
   }
   public static void init() {
   }
   private static void recomputeDerivedFields() {
   }
}
