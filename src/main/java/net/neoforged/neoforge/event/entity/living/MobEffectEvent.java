package net.neoforged.neoforge.event.entity.living;

public abstract class MobEffectEvent extends net.neoforged.neoforge.event.entity.living.LivingEvent {
   protected net.minecraft.world.effect.MobEffectInstance effectInstance;
   protected MobEffectEvent(net.minecraft.world.entity.LivingEntity p0, net.minecraft.world.effect.MobEffectInstance p1) {
      super((net.minecraft.world.entity.LivingEntity)null);
      this.effectInstance = p1;
   }
   public net.minecraft.world.effect.MobEffectInstance getEffectInstance() {
      return this.effectInstance;
   }

   public static class Added extends net.neoforged.neoforge.event.entity.living.MobEffectEvent {
      private net.minecraft.world.effect.MobEffectInstance oldEffectInstance;
      private net.minecraft.world.entity.Entity source;
      public Added(net.minecraft.world.entity.LivingEntity p0, net.minecraft.world.effect.MobEffectInstance p1, net.minecraft.world.effect.MobEffectInstance p2, net.minecraft.world.entity.Entity p3) {
         super((net.minecraft.world.entity.LivingEntity)null, (net.minecraft.world.effect.MobEffectInstance)null);
         this.oldEffectInstance = p1;
         this.source = p3;
      }
      public net.minecraft.world.effect.MobEffectInstance getEffectInstance() {
         return (net.minecraft.world.effect.MobEffectInstance)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.effect.MobEffectInstance.class, this, MobEffectEvent.Added.class, "net/neoforged/neoforge/event/entity/living/MobEffectEvent$Added", "getEffectInstance");
      }
      public net.minecraft.world.effect.MobEffectInstance getOldEffectInstance() {
         return this.oldEffectInstance;
      }
      public net.minecraft.world.entity.Entity getEffectSource() {
         return (net.minecraft.world.entity.Entity)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.entity.Entity.class, this, MobEffectEvent.Added.class, "net/neoforged/neoforge/event/entity/living/MobEffectEvent$Added", "getEffectSource");
      }
   }

   public static class Applicable extends net.neoforged.neoforge.event.entity.living.MobEffectEvent {
      protected net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable.Result result;
      public Applicable(net.minecraft.world.entity.LivingEntity p0, net.minecraft.world.effect.MobEffectInstance p1) {
         super((net.minecraft.world.entity.LivingEntity)null, (net.minecraft.world.effect.MobEffectInstance)null);
      }
      public net.minecraft.world.effect.MobEffectInstance getEffectInstance() {
         return (net.minecraft.world.effect.MobEffectInstance)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.effect.MobEffectInstance.class, this, MobEffectEvent.Applicable.class, "net/neoforged/neoforge/event/entity/living/MobEffectEvent$Applicable", "getEffectInstance");
      }
      public void setResult(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable.Result p0) {
         this.result = p0;
      }
      public net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable.Result getResult() {
         return this.result;
      }
      public boolean getApplicationResult() {
         return false;
      }

      public enum Result {
         APPLY, DEFAULT, DO_NOT_APPLY;
         private Result() {
         }
      }
   }

   public static class Expired extends net.neoforged.neoforge.event.entity.living.MobEffectEvent implements net.neoforged.bus.api.ICancellableEvent {
      public Expired(net.minecraft.world.entity.LivingEntity p0, net.minecraft.world.effect.MobEffectInstance p1) {
         super((net.minecraft.world.entity.LivingEntity)null, (net.minecraft.world.effect.MobEffectInstance)null);
      }
   }

   public static class Remove extends net.neoforged.neoforge.event.entity.living.MobEffectEvent implements net.neoforged.bus.api.ICancellableEvent {
      private net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect;
      private net.neoforged.neoforge.common.EffectCure cure;
      public Remove(net.minecraft.world.entity.LivingEntity p0, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> p1, net.neoforged.neoforge.common.EffectCure p2) {
         super((net.minecraft.world.entity.LivingEntity)null, (net.minecraft.world.effect.MobEffectInstance)null);
         this.effect = p1;
         this.cure = p2;
      }
      public Remove(net.minecraft.world.entity.LivingEntity p0, net.minecraft.world.effect.MobEffectInstance p1, net.neoforged.neoforge.common.EffectCure p2) {
         super((net.minecraft.world.entity.LivingEntity)null, (net.minecraft.world.effect.MobEffectInstance)null);
         this.effect = null;
         this.cure = p2;
      }
      public net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> getEffect() {
         return this.effect;
      }
      public net.neoforged.neoforge.common.EffectCure getCure() {
         return this.cure;
      }
      public net.minecraft.world.effect.MobEffectInstance getEffectInstance() {
         return (net.minecraft.world.effect.MobEffectInstance)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.effect.MobEffectInstance.class, this, MobEffectEvent.Remove.class, "net/neoforged/neoforge/event/entity/living/MobEffectEvent$Remove", "getEffectInstance");
      }
   }
}
