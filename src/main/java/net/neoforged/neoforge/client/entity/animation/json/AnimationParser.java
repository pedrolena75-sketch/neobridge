package net.neoforged.neoforge.client.entity.animation.json;

public final class AnimationParser {
   private static final com.mojang.serialization.Codec<net.neoforged.neoforge.client.entity.animation.AnimationTarget> TARGET_CODEC = null;
   private static final com.mojang.serialization.Codec<net.minecraft.client.animation.AnimationChannel.Interpolation> INTERPOLATION_CODEC = null;
   public static final com.mojang.serialization.MapCodec<net.minecraft.client.animation.AnimationChannel> CHANNEL_CODEC = null;
   private static final com.mojang.serialization.Codec<it.unimi.dsi.fastutil.Pair<java.lang.String, net.minecraft.client.animation.AnimationChannel>> NAMED_CHANNEL_CODEC = null;
   public static final com.mojang.serialization.Codec<net.minecraft.client.animation.AnimationDefinition> CODEC = null;
   private AnimationParser() {
   }
   static com.mojang.serialization.Codec<net.minecraft.client.animation.Keyframe> keyframeCodec(net.neoforged.neoforge.client.entity.animation.AnimationTarget p0) {
      return (com.mojang.serialization.Codec<net.minecraft.client.animation.Keyframe>)dev.neobridge.runtime.LateLink.stub(com.mojang.serialization.Codec.class, null, AnimationParser.class, "net/neoforged/neoforge/client/entity/animation/json/AnimationParser", "keyframeCodec");
   }
   private static java.util.function.UnaryOperator<org.joml.Vector3f> keyframeTargetToUnaryOp(net.neoforged.neoforge.client.entity.animation.AnimationKeyframeTarget p0) {
      return (java.util.function.UnaryOperator<org.joml.Vector3f>)dev.neobridge.runtime.LateLink.stub(java.util.function.UnaryOperator.class, null, AnimationParser.class, "net/neoforged/neoforge/client/entity/animation/json/AnimationParser", "keyframeTargetToUnaryOp");
   }
}
