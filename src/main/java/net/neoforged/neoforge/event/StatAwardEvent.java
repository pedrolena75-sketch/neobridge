package net.neoforged.neoforge.event;

public class StatAwardEvent extends net.neoforged.neoforge.event.entity.player.PlayerEvent implements net.neoforged.bus.api.ICancellableEvent {
   private net.minecraft.stats.Stat<?> stat;
   private int value;
   public StatAwardEvent(net.minecraft.world.entity.player.Player p0, net.minecraft.stats.Stat<?> p1, int p2) {
      super(p0);
      this.stat = p1;
      this.value = p2;
   }
   public net.minecraft.stats.Stat<?> getStat() {
      return this.stat;
   }
   public void setStat(net.minecraft.stats.Stat<?> p0) {
      this.stat = p0;
   }
   public int getValue() {
      return this.value;
   }
   public void setValue(int p0) {
      this.value = p0;
   }
}
