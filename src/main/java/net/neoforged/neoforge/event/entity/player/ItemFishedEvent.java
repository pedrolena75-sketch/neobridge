package net.neoforged.neoforge.event.entity.player;

public class ItemFishedEvent extends net.neoforged.neoforge.event.entity.player.PlayerEvent implements net.neoforged.bus.api.ICancellableEvent {
   private net.minecraft.core.NonNullList<net.minecraft.world.item.ItemStack> stacks;
   private net.minecraft.world.entity.projectile.FishingHook hook;
   private int rodDamage;
   public ItemFishedEvent(java.util.List<net.minecraft.world.item.ItemStack> p0, int p1, net.minecraft.world.entity.projectile.FishingHook p2) {
      super((net.minecraft.world.entity.player.Player)null);
      this.stacks = null;
      this.hook = p2;
   }
   public int getRodDamage() {
      return this.rodDamage;
   }
   public void damageRodBy(int p0) {
   }
   public net.minecraft.core.NonNullList<net.minecraft.world.item.ItemStack> getDrops() {
      return (net.minecraft.core.NonNullList<net.minecraft.world.item.ItemStack>)dev.neobridge.runtime.LateLink.stub(net.minecraft.core.NonNullList.class, this, ItemFishedEvent.class, "net/neoforged/neoforge/event/entity/player/ItemFishedEvent", "getDrops");
   }
   public net.minecraft.world.entity.projectile.FishingHook getHookEntity() {
      return (net.minecraft.world.entity.projectile.FishingHook)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.entity.projectile.FishingHook.class, this, ItemFishedEvent.class, "net/neoforged/neoforge/event/entity/player/ItemFishedEvent", "getHookEntity");
   }
}
