package net.neoforged.neoforge.event.brewing;

public abstract class PotionBrewEvent extends net.neoforged.bus.api.Event {
   private net.minecraft.core.NonNullList<net.minecraft.world.item.ItemStack> stacks;
   protected PotionBrewEvent(net.minecraft.core.NonNullList<net.minecraft.world.item.ItemStack> p0) {
      this.stacks = p0;
   }
   public net.minecraft.world.item.ItemStack getItem(int p0) {
      return p0 >= 0 && p0 < this.stacks.size() ? this.stacks.get(p0) : net.minecraft.world.item.ItemStack.EMPTY;
   }
   public void setItem(int p0, net.minecraft.world.item.ItemStack p1) {
      if (p0 >= 0 && p0 < this.stacks.size()) {
         this.stacks.set(p0, p1);
      }
   }
   public int getLength() {
      return this.stacks.size();
   }

   public static class Post extends net.neoforged.neoforge.event.brewing.PotionBrewEvent {
      public Post(net.minecraft.core.NonNullList<net.minecraft.world.item.ItemStack> p0) {
         super(p0);
      }
   }

   public static class Pre extends net.neoforged.neoforge.event.brewing.PotionBrewEvent implements net.neoforged.bus.api.ICancellableEvent {
      public Pre(net.minecraft.core.NonNullList<net.minecraft.world.item.ItemStack> p0) {
         super(p0);
      }
   }
}
