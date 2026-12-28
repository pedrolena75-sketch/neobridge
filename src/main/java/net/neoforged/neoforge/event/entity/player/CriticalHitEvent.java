package net.neoforged.neoforge.event.entity.player;

public class CriticalHitEvent extends net.neoforged.neoforge.event.entity.player.PlayerEvent {
   private net.minecraft.world.entity.Entity target;
   private float vanillaDmgMultiplier;
   private boolean isVanillaCritical;
   private float dmgMultiplier;
   private boolean isCriticalHit;
   private boolean disableSweep;
   public CriticalHitEvent(net.minecraft.world.entity.player.Player p0, net.minecraft.world.entity.Entity p1, float p2, boolean p3) {
      super(p0);
      this.target = p1;
      this.vanillaDmgMultiplier = p2;
      this.isVanillaCritical = p3;
      this.dmgMultiplier = p2;
      this.isCriticalHit = p3;
      this.disableSweep = p3;
   }
   public net.minecraft.world.entity.Entity getTarget() {
      return this.target;
   }
   public float getDamageMultiplier() {
      return this.dmgMultiplier;
   }
   public void setDamageMultiplier(float p0) {
      this.dmgMultiplier = p0;
   }
   public boolean isCriticalHit() {
      return this.isCriticalHit;
   }
   public void setCriticalHit(boolean p0) {
      this.isCriticalHit = p0;
   }
   public float getVanillaMultiplier() {
      return this.vanillaDmgMultiplier;
   }
   public boolean isVanillaCritical() {
      return this.isVanillaCritical;
   }
   public void setDisableSweep(boolean p0) {
      this.disableSweep = p0;
   }
   public boolean disableSweep() {
      return this.disableSweep;
   }
}
