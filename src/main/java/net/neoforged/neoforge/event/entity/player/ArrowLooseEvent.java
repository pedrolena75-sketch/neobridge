package net.neoforged.neoforge.event.entity.player;

public class ArrowLooseEvent extends net.neoforged.neoforge.event.entity.player.PlayerEvent implements net.neoforged.bus.api.ICancellableEvent {
   private net.minecraft.world.item.ItemStack bow;
   private net.minecraft.world.level.Level level;
   private boolean hasAmmo;
   private int charge;
   public ArrowLooseEvent(net.minecraft.world.entity.player.Player p0, net.minecraft.world.item.ItemStack p1, net.minecraft.world.level.Level p2, int p3, boolean p4) {
      super((net.minecraft.world.entity.player.Player)null);
      this.bow = p1;
      this.level = p2;
      this.hasAmmo = p4;
   }
   public net.minecraft.world.item.ItemStack getBow() {
      return this.bow;
   }
   public net.minecraft.world.level.Level getLevel() {
      return this.level;
   }
   public boolean hasAmmo() {
      return false;
   }
   public int getCharge() {
      return this.charge;
   }
   public void setCharge(int p0) {
      this.charge = p0;
   }
}
