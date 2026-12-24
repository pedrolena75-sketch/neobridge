package net.neoforged.neoforge.event.brewing;

public abstract class PotionBrewEvent extends net.neoforged.bus.api.Event {
   private net.minecraft.core.NonNullList<net.minecraft.world.item.ItemStack> stacks;
   protected PotionBrewEvent(net.minecraft.core.NonNullList<net.minecraft.world.item.ItemStack> p0) {
   }
   public net.minecraft.world.item.ItemStack getItem(int p0) {
      return (net.minecraft.world.item.ItemStack)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.item.ItemStack.class, this, PotionBrewEvent.class, "net/neoforged/neoforge/event/brewing/PotionBrewEvent", "getItem");
   }
   public void setItem(int p0, net.minecraft.world.item.ItemStack p1) {
   }
   public int getLength() {
      return 0;
   }

   public static class Post extends net.neoforged.neoforge.event.brewing.PotionBrewEvent {
      public Post(net.minecraft.core.NonNullList<net.minecraft.world.item.ItemStack> p0) {
         super((net.minecraft.core.NonNullList<net.minecraft.world.item.ItemStack>)null);
      }
   }

   public static class Pre extends net.neoforged.neoforge.event.brewing.PotionBrewEvent implements net.neoforged.bus.api.ICancellableEvent {
      public Pre(net.minecraft.core.NonNullList<net.minecraft.world.item.ItemStack> p0) {
         super((net.minecraft.core.NonNullList<net.minecraft.world.item.ItemStack>)null);
      }
   }
}
