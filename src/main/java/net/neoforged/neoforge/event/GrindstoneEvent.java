package net.neoforged.neoforge.event;

public abstract class GrindstoneEvent extends net.neoforged.bus.api.Event {
   private net.minecraft.world.item.ItemStack top;
   private net.minecraft.world.item.ItemStack bottom;
   private int xp;
   protected GrindstoneEvent(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.ItemStack p1, int p2) {
      this.top = p0;
      this.bottom = p1;
   }
   public net.minecraft.world.item.ItemStack getTopItem() {
      return null;
   }
   public net.minecraft.world.item.ItemStack getBottomItem() {
      return null;
   }
   public int getXp() {
      return this.xp;
   }
   public void setXp(int p0) {
      this.xp = p0;
   }

   public static class OnPlaceItem extends net.neoforged.neoforge.event.GrindstoneEvent implements net.neoforged.bus.api.ICancellableEvent {
      private net.minecraft.world.item.ItemStack output;
      public OnPlaceItem(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.ItemStack p1, int p2) {
         super((net.minecraft.world.item.ItemStack)null, (net.minecraft.world.item.ItemStack)null, 0);
      }
      public net.minecraft.world.item.ItemStack getOutput() {
         return this.output;
      }
      public void setOutput(net.minecraft.world.item.ItemStack p0) {
         this.output = p0;
      }
   }

   public static class OnTakeItem extends net.neoforged.neoforge.event.GrindstoneEvent implements net.neoforged.bus.api.ICancellableEvent {
      private net.minecraft.world.item.ItemStack newTop;
      private net.minecraft.world.item.ItemStack newBottom;
      public OnTakeItem(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.ItemStack p1, int p2) {
         super((net.minecraft.world.item.ItemStack)null, (net.minecraft.world.item.ItemStack)null, 0);
      }
      public net.minecraft.world.item.ItemStack getNewTopItem() {
         return null;
      }
      public net.minecraft.world.item.ItemStack getNewBottomItem() {
         return null;
      }
      public void setNewTopItem(net.minecraft.world.item.ItemStack p0) {
      }
      public void setNewBottomItem(net.minecraft.world.item.ItemStack p0) {
      }
      public int getXp() {
         return 0;
      }
   }
}
