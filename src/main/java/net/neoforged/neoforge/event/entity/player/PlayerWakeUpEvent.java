package net.neoforged.neoforge.event.entity.player;

public class PlayerWakeUpEvent extends net.neoforged.neoforge.event.entity.player.PlayerEvent {
   private boolean wakeImmediately;
   private boolean updateLevel;
   public PlayerWakeUpEvent(net.minecraft.world.entity.player.Player p0, boolean p1, boolean p2) {
      super(p0);
      this.wakeImmediately = p1;
      this.updateLevel = p2;
   }
   public boolean wakeImmediately() {
      return this.wakeImmediately;
   }
   public boolean updateLevel() {
      return this.updateLevel;
   }
}
