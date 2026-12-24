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
      return (org.joml.Vector3f)dev.neobridge.runtime.LateLink.stub(org.joml.Vector3f.class, null, AnimationTarget.class, "net/neoforged/neoforge/client/entity/animation/AnimationTarget", "inverseDegreeVec");
   }
   private static org.joml.Vector3f inverseScaleVec(double p0, double p1, double p2) {
      return (org.joml.Vector3f)dev.neobridge.runtime.LateLink.stub(org.joml.Vector3f.class, null, AnimationTarget.class, "net/neoforged/neoforge/client/entity/animation/AnimationTarget", "inverseScaleVec");
   }
   public boolean equals(java.lang.Object p0) {
      return false;
   }
   public int hashCode() {
      return 0;
   }
   public final java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, AnimationTarget.class, "net/neoforged/neoforge/client/entity/animation/AnimationTarget", "toString");
   }
   public net.minecraft.client.animation.AnimationChannel.Target channelTarget() {
      return (net.minecraft.client.animation.AnimationChannel.Target)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.animation.AnimationChannel.Target.class, this, AnimationTarget.class, "net/neoforged/neoforge/client/entity/animation/AnimationTarget", "channelTarget");
   }
   public net.neoforged.neoforge.client.entity.animation.AnimationKeyframeTarget keyframeTarget() {
      return (net.neoforged.neoforge.client.entity.animation.AnimationKeyframeTarget)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.entity.animation.AnimationKeyframeTarget.class, this, AnimationTarget.class, "net/neoforged/neoforge/client/entity/animation/AnimationTarget", "keyframeTarget");
   }
   public net.neoforged.neoforge.client.entity.animation.AnimationKeyframeTarget inverseKeyframeTarget() {
      return (net.neoforged.neoforge.client.entity.animation.AnimationKeyframeTarget)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.entity.animation.AnimationKeyframeTarget.class, this, AnimationTarget.class, "net/neoforged/neoforge/client/entity/animation/AnimationTarget", "inverseKeyframeTarget");
   }
}
