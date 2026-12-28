package net.neoforged.neoforge.event.entity.living;

public class EnderManAngerEvent extends net.neoforged.neoforge.event.entity.living.LivingEvent implements net.neoforged.bus.api.ICancellableEvent {
   private net.minecraft.world.entity.player.Player player;
   public EnderManAngerEvent(net.minecraft.world.entity.monster.EnderMan p0, net.minecraft.world.entity.player.Player p1) {
      super(p0);
      this.player = p1;
   }
   public net.minecraft.world.entity.player.Player getPlayer() {
      return this.player;
   }
   public net.minecraft.world.entity.monster.EnderMan getEntity() {
      return (net.minecraft.world.entity.monster.EnderMan)super.getEntity();
   }
}
