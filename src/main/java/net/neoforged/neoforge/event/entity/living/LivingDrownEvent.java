package net.neoforged.neoforge.event.entity.living;

public class LivingDrownEvent extends net.neoforged.neoforge.event.entity.living.LivingEvent implements net.neoforged.bus.api.ICancellableEvent {
   private boolean isDrowning;
   private float damageAmount;
   private int bubbleCount;
   public LivingDrownEvent(net.minecraft.world.entity.LivingEntity p0, boolean p1, float p2, int p3) {
      super(p0);
      this.isDrowning = p1;
      this.damageAmount = p2;
      this.bubbleCount = p3;
   }
   public LivingDrownEvent(net.minecraft.world.entity.LivingEntity p0) {
      this(p0, p0.getAirSupply() <= -20, 2.0F, 8);
   }
   public boolean isDrowning() {
      return this.isDrowning;
   }
   public void setDrowning(boolean p0) {
      this.isDrowning = p0;
   }
   public float getDamageAmount() {
      return this.damageAmount;
   }
   public void setDamageAmount(float p0) {
      this.damageAmount = p0;
   }
   public int getBubbleCount() {
      return this.bubbleCount;
   }
   public void setBubbleCount(int p0) {
      this.bubbleCount = p0;
   }
   public void setCanceled(boolean p0) {
      net.neoforged.bus.api.ICancellableEvent.super.setCanceled(p0);
   }
}
