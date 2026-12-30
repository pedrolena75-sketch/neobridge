package net.neoforged.neoforge.event.entity.living;

import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.ICancellableEvent;

public class LivingChangeTargetEvent extends LivingEvent implements ICancellableEvent {
   private final LivingChangeTargetEvent.ILivingTargetType targetType;
   private final LivingEntity originalTarget;
   private LivingEntity newTarget;

   public LivingChangeTargetEvent(LivingEntity livingEntity, LivingEntity originalTarget, LivingChangeTargetEvent.ILivingTargetType targetType) {
      super(livingEntity);
      this.originalTarget = originalTarget;
      this.newTarget = originalTarget;
      this.targetType = targetType;
   }

   /** Os tres nomes do Forge. */
   public LivingEntity getNewTarget() {
      return this.getNewAboutToBeSetTarget();
   }

   public void setNewTarget(LivingEntity newTarget) {
      this.setNewAboutToBeSetTarget(newTarget);
   }

   public LivingEntity getOriginalTarget() {
      return this.getOriginalAboutToBeSetTarget();
   }

   public LivingEntity getNewAboutToBeSetTarget() {
      return this.newTarget;
   }

   public void setNewAboutToBeSetTarget(LivingEntity newTarget) {
      this.newTarget = newTarget;
   }

   public LivingChangeTargetEvent.ILivingTargetType getTargetType() {
      return this.targetType;
   }

   public LivingEntity getOriginalAboutToBeSetTarget() {
      return this.originalTarget;
   }

   public interface ILivingTargetType {
   }

   public enum LivingTargetType implements LivingChangeTargetEvent.ILivingTargetType {
      MOB_TARGET,
      BEHAVIOR_TARGET;
   }
}
