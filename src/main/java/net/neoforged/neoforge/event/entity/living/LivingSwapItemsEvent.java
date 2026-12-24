package net.neoforged.neoforge.event.entity.living;

public abstract class LivingSwapItemsEvent extends net.neoforged.neoforge.event.entity.living.LivingEvent {
   public LivingSwapItemsEvent(net.minecraft.world.entity.LivingEntity p0) {
      super((net.minecraft.world.entity.LivingEntity)null);
   }

   public static class Hands extends net.neoforged.neoforge.event.entity.living.LivingSwapItemsEvent implements net.neoforged.bus.api.ICancellableEvent {
      private net.minecraft.world.item.ItemStack toMainHand;
      private net.minecraft.world.item.ItemStack toOffHand;
      public Hands(net.minecraft.world.entity.LivingEntity p0) {
         super((net.minecraft.world.entity.LivingEntity)null);
      }
      public net.minecraft.world.item.ItemStack getItemSwappedToMainHand() {
         return (net.minecraft.world.item.ItemStack)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.item.ItemStack.class, this, LivingSwapItemsEvent.Hands.class, "net/neoforged/neoforge/event/entity/living/LivingSwapItemsEvent$Hands", "getItemSwappedToMainHand");
      }
      public net.minecraft.world.item.ItemStack getItemSwappedToOffHand() {
         return (net.minecraft.world.item.ItemStack)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.item.ItemStack.class, this, LivingSwapItemsEvent.Hands.class, "net/neoforged/neoforge/event/entity/living/LivingSwapItemsEvent$Hands", "getItemSwappedToOffHand");
      }
      public void setItemSwappedToMainHand(net.minecraft.world.item.ItemStack p0) {
      }
      public void setItemSwappedToOffHand(net.minecraft.world.item.ItemStack p0) {
      }
   }
}
