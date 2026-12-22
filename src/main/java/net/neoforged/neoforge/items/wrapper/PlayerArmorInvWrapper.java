package net.neoforged.neoforge.items.wrapper;

import net.minecraft.world.entity.player.Inventory;

public class PlayerArmorInvWrapper extends RangedWrapper {
   private final Inventory inventoryPlayer;

   public PlayerArmorInvWrapper(Inventory inv) {
      super(new InvWrapper(inv), inv.items.size(), inv.items.size() + inv.armor.size());
      this.inventoryPlayer = inv;
   }

   public Inventory getInventoryPlayer() {
      return this.inventoryPlayer;
   }
}
