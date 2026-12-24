package net.neoforged.neoforge.event.entity.player;

public class AnvilRepairEvent extends net.neoforged.neoforge.event.entity.player.PlayerEvent {
   private net.minecraft.world.item.ItemStack left;
   private net.minecraft.world.item.ItemStack right;
   private net.minecraft.world.item.ItemStack output;
   private float breakChance;
   public AnvilRepairEvent(net.minecraft.world.entity.player.Player p0, net.minecraft.world.item.ItemStack p1, net.minecraft.world.item.ItemStack p2, net.minecraft.world.item.ItemStack p3) {
      super((net.minecraft.world.entity.player.Player)null);
      this.left = p1;
      this.right = p2;
      this.output = p3;
   }
   public net.minecraft.world.item.ItemStack getOutput() {
      return this.output;
   }
   public net.minecraft.world.item.ItemStack getLeft() {
      return this.left;
   }
   public net.minecraft.world.item.ItemStack getRight() {
      return this.right;
   }
   public float getBreakChance() {
      return this.breakChance;
   }
   public void setBreakChance(float p0) {
      this.breakChance = p0;
   }
}
