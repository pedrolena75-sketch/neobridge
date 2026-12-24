package net.neoforged.neoforge.items;

public abstract class StackCopySlot extends net.minecraft.world.inventory.Slot {
   private static final net.minecraft.world.Container emptyInventory = null;
   private net.minecraft.world.item.ItemStack cachedReturnedStack;
   public StackCopySlot(int p0, int p1) {
      super((net.minecraft.world.Container)null, 0, 0, 0);
   }
   protected abstract net.minecraft.world.item.ItemStack getStackCopy();
   protected abstract void setStackCopy(net.minecraft.world.item.ItemStack p0);
   public final net.minecraft.world.item.ItemStack getItem() {
      return (net.minecraft.world.item.ItemStack)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.item.ItemStack.class, this, StackCopySlot.class, "net/neoforged/neoforge/items/StackCopySlot", "getItem");
   }
   public final void set(net.minecraft.world.item.ItemStack p0) {
   }
   public final void setChanged() {
   }
   public final net.minecraft.world.item.ItemStack remove(int p0) {
      return (net.minecraft.world.item.ItemStack)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.item.ItemStack.class, this, StackCopySlot.class, "net/neoforged/neoforge/items/StackCopySlot", "remove");
   }
}
