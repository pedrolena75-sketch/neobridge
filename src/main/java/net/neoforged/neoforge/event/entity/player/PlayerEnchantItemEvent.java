package net.neoforged.neoforge.event.entity.player;

public class PlayerEnchantItemEvent extends net.neoforged.neoforge.event.entity.player.PlayerEvent {
   private net.minecraft.world.item.ItemStack enchantedItem;
   private java.util.List<net.minecraft.world.item.enchantment.EnchantmentInstance> enchantments;
   public PlayerEnchantItemEvent(net.minecraft.world.entity.player.Player p0, net.minecraft.world.item.ItemStack p1, java.util.List<net.minecraft.world.item.enchantment.EnchantmentInstance> p2) {
      super((net.minecraft.world.entity.player.Player)null);
      this.enchantedItem = p1;
      this.enchantments = p2;
   }
   public net.minecraft.world.item.ItemStack getEnchantedItem() {
      return this.enchantedItem;
   }
   public java.util.List<net.minecraft.world.item.enchantment.EnchantmentInstance> getEnchantments() {
      return this.enchantments;
   }
}
