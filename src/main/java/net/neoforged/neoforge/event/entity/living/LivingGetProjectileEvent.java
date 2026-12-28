package net.neoforged.neoforge.event.entity.living;

public class LivingGetProjectileEvent extends net.neoforged.neoforge.event.entity.living.LivingEvent {
   private net.minecraft.world.item.ItemStack projectileWeaponItemStack;
   private net.minecraft.world.item.ItemStack projectileItemStack;
   public LivingGetProjectileEvent(net.minecraft.world.entity.LivingEntity p0, net.minecraft.world.item.ItemStack p1, net.minecraft.world.item.ItemStack p2) {
      super(p0);
      this.projectileWeaponItemStack = p1;
      this.projectileItemStack = p2;
   }
   public net.minecraft.world.item.ItemStack getProjectileWeaponItemStack() {
      return this.projectileWeaponItemStack;
   }
   public net.minecraft.world.item.ItemStack getProjectileItemStack() {
      return this.projectileItemStack;
   }
   public void setProjectileItemStack(net.minecraft.world.item.ItemStack p0) {
      this.projectileItemStack = p0;
   }
}
