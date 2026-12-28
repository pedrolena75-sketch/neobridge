package net.neoforged.neoforge.event.enchanting;

public class GetEnchantmentLevelEvent extends net.neoforged.bus.api.Event {
   protected net.minecraft.world.item.ItemStack stack;
   protected net.minecraft.world.item.enchantment.ItemEnchantments.Mutable enchantments;
   protected net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment> targetEnchant;
   protected net.minecraft.core.HolderLookup.RegistryLookup<net.minecraft.world.item.enchantment.Enchantment> lookup;
   public GetEnchantmentLevelEvent(net.minecraft.world.item.ItemStack p0, net.minecraft.world.item.enchantment.ItemEnchantments.Mutable p1, net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment> p2, net.minecraft.core.HolderLookup.RegistryLookup<net.minecraft.world.item.enchantment.Enchantment> p3) {
      this.stack = p0;
      this.enchantments = p1;
      this.targetEnchant = p2;
      this.lookup = p3;
   }
   public net.minecraft.world.item.ItemStack getStack() {
      return this.stack;
   }
   public net.minecraft.world.item.enchantment.ItemEnchantments.Mutable getEnchantments() {
      return this.enchantments;
   }
   public net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment> getTargetEnchant() {
      return this.targetEnchant;
   }
   public boolean isTargetting(net.minecraft.core.Holder<net.minecraft.world.item.enchantment.Enchantment> p0) {
      return this.targetEnchant == null || this.targetEnchant.is(p0);
   }
   public boolean isTargetting(net.minecraft.resources.ResourceKey<net.minecraft.world.item.enchantment.Enchantment> p0) {
      return this.targetEnchant == null || this.targetEnchant.is(p0);
   }
   public java.util.Optional<net.minecraft.core.Holder.Reference<net.minecraft.world.item.enchantment.Enchantment>> getHolder(net.minecraft.resources.ResourceKey<net.minecraft.world.item.enchantment.Enchantment> p0) {
      return this.lookup.get(p0);
   }
   public net.minecraft.core.HolderLookup.RegistryLookup<net.minecraft.world.item.enchantment.Enchantment> getLookup() {
      return this.lookup;
   }
}
