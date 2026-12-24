package net.neoforged.neoforge.event.entity.player;

public class CriticalHitEvent extends net.neoforged.neoforge.event.entity.player.PlayerEvent {
   private net.minecraft.world.entity.Entity target;
   private float vanillaDmgMultiplier;
   private boolean isVanillaCritical;
   private float dmgMultiplier;
   private boolean isCriticalHit;
   private boolean disableSweep;
   public CriticalHitEvent(net.minecraft.world.entity.player.Player p0, net.minecraft.world.entity.Entity p1, float p2, boolean p3) {
      super((net.minecraft.world.entity.player.Player)null);
      this.target = p1;
      this.vanillaDmgMultiplier = p2;
      this.isVanillaCritical = p3;
   }
   public net.minecraft.world.entity.Entity getTarget() {
      return this.target;
   }
   public float getDamageMultiplier() {
      return 0.0F;
   }
   public void setDamageMultiplier(float p0) {
   }
   public boolean isCriticalHit() {
      return false;
   }
   public void setCriticalHit(boolean p0) {
   }
   public float getVanillaMultiplier() {
      return 0.0F;
   }
   public boolean isVanillaCritical() {
      return false;
   }
   public void setDisableSweep(boolean p0) {
      this.disableSweep = p0;
   }
   public boolean disableSweep() {
      return false;
   }
}
