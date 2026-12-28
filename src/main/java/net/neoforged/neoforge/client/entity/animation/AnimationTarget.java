package net.neoforged.neoforge.client.entity.animation;

public final class AnimationTarget {
   private net.minecraft.client.animation.AnimationChannel.Target channelTarget;
   private net.neoforged.neoforge.client.entity.animation.AnimationKeyframeTarget keyframeTarget;
   private net.neoforged.neoforge.client.entity.animation.AnimationKeyframeTarget inverseKeyframeTarget;
   public static final net.neoforged.neoforge.client.entity.animation.AnimationTarget POSITION = new net.neoforged.neoforge.client.entity.animation.AnimationTarget(net.minecraft.client.animation.AnimationChannel.Targets.POSITION, net.minecraft.client.animation.KeyframeAnimations::posVec, net.minecraft.client.animation.KeyframeAnimations::posVec);
   public static final net.neoforged.neoforge.client.entity.animation.AnimationTarget ROTATION = new net.neoforged.neoforge.client.entity.animation.AnimationTarget(net.minecraft.client.animation.AnimationChannel.Targets.ROTATION, net.minecraft.client.animation.KeyframeAnimations::degreeVec, net.neoforged.neoforge.client.entity.animation.AnimationTarget::inverseDegreeVec);
   public static final net.neoforged.neoforge.client.entity.animation.AnimationTarget SCALE = new net.neoforged.neoforge.client.entity.animation.AnimationTarget(net.minecraft.client.animation.AnimationChannel.Targets.SCALE, net.minecraft.client.animation.KeyframeAnimations::scaleVec, net.neoforged.neoforge.client.entity.animation.AnimationTarget::inverseScaleVec);
   public AnimationTarget(net.minecraft.client.animation.AnimationChannel.Target p0, net.neoforged.neoforge.client.entity.animation.AnimationKeyframeTarget p1, net.neoforged.neoforge.client.entity.animation.AnimationKeyframeTarget p2) {
      this.channelTarget = p0;
      this.keyframeTarget = p1;
      this.inverseKeyframeTarget = p2;
   }
   private static org.joml.Vector3f inverseDegreeVec(float p0, float p1, float p2) {
      return new org.joml.Vector3f(p0 * net.minecraft.util.Mth.RAD_TO_DEG, p1 * net.minecraft.util.Mth.RAD_TO_DEG, p2 * net.minecraft.util.Mth.RAD_TO_DEG);
   }
   private static org.joml.Vector3f inverseScaleVec(double p0, double p1, double p2) {
      return new org.joml.Vector3f((float)(p0 + 1.0), (float)(p1 + 1.0), (float)(p2 + 1.0));
   }
   public boolean equals(java.lang.Object p0) {
      return false;
   }
   public int hashCode() {
      return 0;
   }
   public final java.lang.String toString() {
      return "AnimationTarget[channelTarget=" + this.channelTarget + ", keyframeTarget=" + this.keyframeTarget + ", inverseKeyframeTarget=" + this.inverseKeyframeTarget + "]";
   }
   public net.minecraft.client.animation.AnimationChannel.Target channelTarget() {
      return this.channelTarget;
   }
   public net.neoforged.neoforge.client.entity.animation.AnimationKeyframeTarget keyframeTarget() {
      return this.keyframeTarget;
   }
   public net.neoforged.neoforge.client.entity.animation.AnimationKeyframeTarget inverseKeyframeTarget() {
      return this.inverseKeyframeTarget;
   }
}
