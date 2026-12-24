package net.neoforged.neoforge.event;

public class ItemStackedOnOtherEvent extends net.neoforged.bus.api.Event implements net.neoforged.bus.api.ICancellableEvent {
   private net.minecraft.world.item.ItemStack carriedItem;
   private net.minecraft.world.item.ItemStack stackedOnItem;
   private net.minecraft.world.inventory.Slot slot;
   private net.minecraft.world.inventory.ClickAction action;
   private net.minecraft.world.entity.player.Player player;
   private net.minecraft.world.entity.SlotAccess carriedSlotAccess;
   public ItemStackedOnOtherEvent(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.ItemStack p1, net.minecraft.world.inventory.Slot p2, net.minecraft.world.inventory.ClickAction p3, net.minecraft.world.entity.player.Player p4, net.minecraft.world.entity.SlotAccess p5) {
      this.carriedItem = p0;
      this.stackedOnItem = p1;
      this.slot = p2;
      this.action = p3;
      this.player = p4;
      this.carriedSlotAccess = p5;
   }
   public net.minecraft.world.item.ItemStack getCarriedItem() {
      return this.carriedItem;
   }
   public net.minecraft.world.item.ItemStack getStackedOnItem() {
      return this.stackedOnItem;
   }
   public net.minecraft.world.inventory.Slot getSlot() {
      return this.slot;
   }
   public net.minecraft.world.inventory.ClickAction getClickAction() {
      return (net.minecraft.world.inventory.ClickAction)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.inventory.ClickAction.class, this, ItemStackedOnOtherEvent.class, "net/neoforged/neoforge/event/ItemStackedOnOtherEvent", "getClickAction");
   }
   public net.minecraft.world.entity.player.Player getPlayer() {
      return this.player;
   }
   public net.minecraft.world.entity.SlotAccess getCarriedSlotAccess() {
      return this.carriedSlotAccess;
   }
}
