package net.neoforged.neoforge.client.entity.animation;

public final class AnimationTarget {
   private net.minecraft.client.animation.AnimationChannel.Target channelTarget;
   private net.neoforged.neoforge.client.entity.animation.AnimationKeyframeTarget keyframeTarget;
   private net.neoforged.neoforge.client.entity.animation.AnimationKeyframeTarget inverseKeyframeTarget;
   public static final net.neoforged.neoforge.client.entity.animation.AnimationTarget POSITION = null;
   public static final net.neoforged.neoforge.client.entity.animation.AnimationTarget ROTATION = null;
   public static final net.neoforged.neoforge.client.entity.animation.AnimationTarget SCALE = null;
   public AnimationTarget(net.minecraft.client.animation.AnimationChannel.Target p0, net.neoforged.neoforge.client.entity.animation.AnimationKeyframeTarget p1, net.neoforged.neoforge.client.entity.animation.AnimationKeyframeTarget p2) {
      this.channelTarget = p0;
      this.keyframeTarget = p1;
      this.inverseKeyframeTarget = p2;
   }
   private static org.joml.Vector3f inverseDegreeVec(float p0, float p1, float p2) {
      return null;
   }
   private static org.joml.Vector3f inverseScaleVec(double p0, double p1, double p2) {
      return null;
   }
   public boolean equals(java.lang.Object p0) {
      return false;
   }
   public int hashCode() {
      return 0;
   }
   public final java.lang.String toString() {
      return null;
   }
   public net.minecraft.client.animation.AnimationChannel.Target channelTarget() {
      return null;
   }
   public net.neoforged.neoforge.client.entity.animation.AnimationKeyframeTarget keyframeTarget() {
      return null;
   }
   public net.neoforged.neoforge.client.entity.animation.AnimationKeyframeTarget inverseKeyframeTarget() {
      return null;
   }
}
