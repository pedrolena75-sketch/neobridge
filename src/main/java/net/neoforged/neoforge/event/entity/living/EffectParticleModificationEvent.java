package net.neoforged.neoforge.event.entity.living;

public class EffectParticleModificationEvent extends net.neoforged.neoforge.event.entity.living.LivingEvent {
   private net.minecraft.world.effect.MobEffectInstance effect;
   private net.minecraft.core.particles.ParticleOptions originalOptions;
   private net.minecraft.core.particles.ParticleOptions options;
   private boolean isVisible;
   public EffectParticleModificationEvent(net.minecraft.world.entity.LivingEntity p0, net.minecraft.world.effect.MobEffectInstance p1) {
      super((net.minecraft.world.entity.LivingEntity)null);
      this.effect = p1;
      this.originalOptions = null;
   }
   public net.minecraft.world.effect.MobEffectInstance getEffect() {
      return this.effect;
   }
   public net.minecraft.core.particles.ParticleOptions getOriginalParticleOptions() {
      return (net.minecraft.core.particles.ParticleOptions)dev.neobridge.runtime.LateLink.stub(net.minecraft.core.particles.ParticleOptions.class, this, EffectParticleModificationEvent.class, "net/neoforged/neoforge/event/entity/living/EffectParticleModificationEvent", "getOriginalParticleOptions");
   }
   public net.minecraft.core.particles.ParticleOptions getParticleOptions() {
      return (net.minecraft.core.particles.ParticleOptions)dev.neobridge.runtime.LateLink.stub(net.minecraft.core.particles.ParticleOptions.class, this, EffectParticleModificationEvent.class, "net/neoforged/neoforge/event/entity/living/EffectParticleModificationEvent", "getParticleOptions");
   }
   public void setParticleOptions(net.minecraft.core.particles.ParticleOptions p0) {
   }
   public boolean isVisible() {
      return false;
   }
   public void setVisible(boolean p0) {
   }
}
