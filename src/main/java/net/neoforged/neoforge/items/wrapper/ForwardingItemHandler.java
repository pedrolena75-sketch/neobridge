package net.neoforged.neoforge.items.wrapper;

public class ForwardingItemHandler implements net.neoforged.neoforge.items.IItemHandler {
   protected java.util.function.Supplier<net.neoforged.neoforge.items.IItemHandler> delegate;
   public ForwardingItemHandler(net.neoforged.neoforge.items.IItemHandler p0) {
      this.delegate = null;
   }
   public ForwardingItemHandler(java.util.function.Supplier<net.neoforged.neoforge.items.IItemHandler> p0) {
      this.delegate = p0;
   }
   public int getSlots() {
      return 0;
   }
   public net.minecraft.world.item.ItemStack getStackInSlot(int p0) {
      return (net.minecraft.world.item.ItemStack)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.item.ItemStack.class, this, ForwardingItemHandler.class, "net/neoforged/neoforge/items/wrapper/ForwardingItemHandler", "getStackInSlot");
   }
   public net.minecraft.world.item.ItemStack insertItem(int p0, net.minecraft.world.item.ItemStack p1, boolean p2) {
      return (net.minecraft.world.item.ItemStack)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.item.ItemStack.class, this, ForwardingItemHandler.class, "net/neoforged/neoforge/items/wrapper/ForwardingItemHandler", "insertItem");
   }
   public net.minecraft.world.item.ItemStack extractItem(int p0, int p1, boolean p2) {
      return (net.minecraft.world.item.ItemStack)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.item.ItemStack.class, this, ForwardingItemHandler.class, "net/neoforged/neoforge/items/wrapper/ForwardingItemHandler", "extractItem");
   }
   public int getSlotLimit(int p0) {
      return 0;
   }
   public boolean isItemValid(int p0, net.minecraft.world.item.ItemStack p1) {
      return false;
   }
}
