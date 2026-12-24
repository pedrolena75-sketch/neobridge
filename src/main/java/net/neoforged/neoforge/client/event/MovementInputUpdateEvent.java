package net.neoforged.neoforge.client.event;

public class MovementInputUpdateEvent extends net.neoforged.neoforge.event.entity.player.PlayerEvent {
   private net.minecraft.client.player.Input input;
   public MovementInputUpdateEvent(net.minecraft.world.entity.player.Player p0, net.minecraft.client.player.Input p1) {
      super((net.minecraft.world.entity.player.Player)null);
      this.input = p1;
   }
   public net.minecraft.client.player.Input getInput() {
      return this.input;
   }
}
