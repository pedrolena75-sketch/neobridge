package net.neoforged.neoforge.event.entity.living;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.ICancellableEvent;

/** O LivingDamageEvent do Forge, que e um so e se cancela. O do NeoForge, com o mesmo nome, e outro (Pre e Post). */
public class ForgeLivingDamageEvent extends LivingEvent implements ICancellableEvent {
   private final DamageSource source;
   private float amount;

   public ForgeLivingDamageEvent(LivingEntity entity, DamageSource source, float amount) {
      super(entity);
      this.source = source;
      this.amount = amount;
   }

   public DamageSource getSource() {
      return this.source;
   }

   public float getAmount() {
      return this.amount;
   }

   public void setAmount(float amount) {
      this.amount = amount;
   }
}
