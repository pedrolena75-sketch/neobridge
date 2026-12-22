package net.neoforged.neoforge.event.entity.living;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.common.damagesource.DamageContainer;

public abstract class LivingDamageEvent extends LivingEvent {
   protected final DamageContainer container;

   protected LivingDamageEvent(LivingEntity entity, DamageContainer container) {
      super(entity);
      this.container = container;
   }

   public static class Pre extends LivingDamageEvent {
      public Pre(LivingEntity entity, DamageContainer container) {
         super(entity, container);
      }

      public DamageContainer getContainer() {
         return this.container;
      }

      public float getOriginalDamage() {
         return this.container.getOriginalDamage();
      }

      public DamageSource getSource() {
         return this.container.getSource();
      }

      public float getNewDamage() {
         return this.container.getNewDamage();
      }

      public void setNewDamage(float newDamage) {
         this.container.setNewDamage(newDamage);
      }
   }

   public static class Post extends LivingDamageEvent {
      public Post(LivingEntity entity, DamageContainer container) {
         super(entity, container);
      }

      public float getOriginalDamage() {
         return this.container.getOriginalDamage();
      }

      public DamageSource getSource() {
         return this.container.getSource();
      }

      public float getNewDamage() {
         return this.container.getNewDamage();
      }

      public float getBlockedDamage() {
         return this.container.getBlockedDamage();
      }

      public float getShieldDamage() {
         return this.container.getShieldDamage();
      }

      public int getPostAttackInvulnerabilityTicks() {
         return this.container.getPostAttackInvulnerabilityTicks();
      }
   }
}
