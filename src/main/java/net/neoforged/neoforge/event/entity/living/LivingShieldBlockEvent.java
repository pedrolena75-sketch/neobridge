package net.neoforged.neoforge.event.entity.living;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.common.damagesource.DamageContainer;

public class LivingShieldBlockEvent extends LivingEvent implements ICancellableEvent {
   private final DamageContainer container;
   private final boolean originalBlocked;
   private float blockedDamage;
   private float shieldDamage;
   private boolean blocked;

   public LivingShieldBlockEvent(LivingEntity blocker, DamageContainer container, boolean originalBlockedState) {
      super(blocker);
      this.container = container;
      this.originalBlocked = originalBlockedState;
      this.blocked = originalBlockedState;
      this.blockedDamage = container.getNewDamage();
      this.shieldDamage = container.getNewDamage();
   }

   public DamageContainer getDamageContainer() {
      return this.container;
   }

   public DamageSource getDamageSource() {
      return this.container.getSource();
   }

   public float getOriginalBlockedDamage() {
      return this.container.getNewDamage();
   }

   public float getBlockedDamage() {
      return this.blocked ? this.blockedDamage : 0.0F;
   }

   public float shieldDamage() {
      return this.blocked ? this.shieldDamage : 0.0F;
   }

   public void setBlockedDamage(float blocked) {
      this.blockedDamage = Math.min(blocked, this.container.getNewDamage());
   }

   public void setShieldDamage(float damage) {
      this.shieldDamage = damage;
   }

   public boolean getOriginalBlock() {
      return this.originalBlocked;
   }

   public boolean getBlocked() {
      return this.blocked;
   }

   public void setBlocked(boolean isBlocked) {
      this.blocked = isBlocked;
   }
}
