package net.neoforged.neoforge.event.entity.player;

public class PlayerFlyableFallEvent extends net.neoforged.neoforge.event.entity.player.PlayerEvent {
   private float distance;
   private float multiplier;
   public PlayerFlyableFallEvent(net.minecraft.world.entity.player.Player p0, float p1, float p2) {
      super(p0);
      this.distance = p1;
      this.multiplier = p2;
   }
   public float getDistance() {
      return this.distance;
   }
   public void setDistance(float p0) {
      this.distance = p0;
   }
   public float getMultiplier() {
      return this.multiplier;
   }
   public void setMultiplier(float p0) {
      this.multiplier = p0;
   }
}
