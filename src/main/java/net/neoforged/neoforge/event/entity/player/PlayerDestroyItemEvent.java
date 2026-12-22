package net.neoforged.neoforge.event.entity.player;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class PlayerDestroyItemEvent extends PlayerEvent {
   private final ItemStack original;
   private final InteractionHand hand;

   public PlayerDestroyItemEvent(Player player, ItemStack original, InteractionHand hand) {
      super(player);
      this.original = original;
      this.hand = hand;
   }

   public ItemStack getOriginal() {
      return this.original;
   }

   public InteractionHand getHand() {
      return this.hand;
   }
}
