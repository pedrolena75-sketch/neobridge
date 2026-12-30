package net.neoforged.neoforge.event.entity.living;

import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.EntityEvent;

public abstract class LivingEvent extends EntityEvent {
   private final LivingEntity livingEntity;

   public LivingEvent(LivingEntity entity) {
      super(entity);
      this.livingEntity = entity;
   }

   public LivingEntity getEntity() {
      return this.livingEntity;
   }

   public static class LivingVisibilityEvent extends LivingEvent {
      private double visibilityModifier;
      private final net.minecraft.world.entity.Entity lookingEntity;

      public LivingVisibilityEvent(LivingEntity livingEntity, net.minecraft.world.entity.Entity lookingEntity, double originalMultiplier) {
         super(livingEntity);
         this.visibilityModifier = originalMultiplier;
         this.lookingEntity = lookingEntity;
      }

      public void modifyVisibility(double mod) {
         this.visibilityModifier *= mod;
      }

      public double getVisibilityModifier() {
         return this.visibilityModifier;
      }

      public net.minecraft.world.entity.Entity getLookingEntity() {
         return this.lookingEntity;
      }
   }

   public static class LivingJumpEvent extends LivingEvent {
      public LivingJumpEvent(LivingEntity entity) {
         super(entity);
      }
   }

   /** Do Forge: um bicho ou jogador vai fazer o seu tick. */
   public static class LivingTickEvent extends LivingEvent implements net.neoforged.bus.api.ICancellableEvent {
      public LivingTickEvent(LivingEntity entity) {
         super(entity);
      }
   }
}
