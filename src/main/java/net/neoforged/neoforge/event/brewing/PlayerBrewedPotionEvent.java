package net.neoforged.neoforge.event.brewing;

public class PlayerBrewedPotionEvent extends net.neoforged.neoforge.event.entity.player.PlayerEvent {
   private net.minecraft.world.item.ItemStack stack;
   public PlayerBrewedPotionEvent(net.minecraft.world.entity.player.Player p0, net.minecraft.world.item.ItemStack p1) {
      super((net.minecraft.world.entity.player.Player)null);
      this.stack = p1;
   }
   public net.minecraft.world.item.ItemStack getStack() {
      return this.stack;
   }
}
