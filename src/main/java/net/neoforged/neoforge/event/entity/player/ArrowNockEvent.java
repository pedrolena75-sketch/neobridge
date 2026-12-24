package net.neoforged.neoforge.event.entity.player;

public class ArrowNockEvent extends net.neoforged.neoforge.event.entity.player.PlayerEvent implements net.neoforged.bus.api.ICancellableEvent {
   private net.minecraft.world.item.ItemStack bow;
   private net.minecraft.world.InteractionHand hand;
   private net.minecraft.world.level.Level level;
   private boolean hasAmmo;
   private net.minecraft.world.InteractionResultHolder<net.minecraft.world.item.ItemStack> action;
   public ArrowNockEvent(net.minecraft.world.entity.player.Player p0, net.minecraft.world.item.ItemStack p1, net.minecraft.world.InteractionHand p2, net.minecraft.world.level.Level p3, boolean p4) {
      super((net.minecraft.world.entity.player.Player)null);
      this.bow = p1;
      this.hand = p2;
      this.level = p3;
      this.hasAmmo = p4;
   }
   public net.minecraft.world.item.ItemStack getBow() {
      return this.bow;
   }
   public net.minecraft.world.level.Level getLevel() {
      return this.level;
   }
   public net.minecraft.world.InteractionHand getHand() {
      return this.hand;
   }
   public boolean hasAmmo() {
      return false;
   }
   public net.minecraft.world.InteractionResultHolder<net.minecraft.world.item.ItemStack> getAction() {
      return this.action;
   }
   public void setAction(net.minecraft.world.InteractionResultHolder<net.minecraft.world.item.ItemStack> p0) {
      this.action = p0;
   }
}
