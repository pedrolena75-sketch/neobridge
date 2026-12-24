package net.neoforged.neoforge.event.entity.living;

public class LivingHealEvent extends net.neoforged.neoforge.event.entity.living.LivingEvent implements net.neoforged.bus.api.ICancellableEvent {
   private float amount;
   public LivingHealEvent(net.minecraft.world.entity.LivingEntity p0, float p1) {
      super((net.minecraft.world.entity.LivingEntity)null);
   }
   public float getAmount() {
      return this.amount;
   }
   public void setAmount(float p0) {
      this.amount = p0;
   }
}
