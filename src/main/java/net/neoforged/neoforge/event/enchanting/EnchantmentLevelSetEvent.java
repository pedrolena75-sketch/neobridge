package net.neoforged.neoforge.event.enchanting;

public class EnchantmentLevelSetEvent extends net.neoforged.bus.api.Event {
   private net.minecraft.world.level.Level level;
   private net.minecraft.core.BlockPos pos;
   private int enchantRow;
   private int power;
   private net.minecraft.world.item.ItemStack itemStack;
   private int originalLevel;
   private int enchantLevel;
   public EnchantmentLevelSetEvent(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, int p2, int p3, net.minecraft.world.item.ItemStack p4, int p5) {
      this.level = p0;
      this.pos = p1;
      this.enchantRow = p2;
      this.power = p3;
      this.itemStack = p4;
      this.originalLevel = p5;
   }
   public net.minecraft.world.level.Level getLevel() {
      return this.level;
   }
   public net.minecraft.core.BlockPos getPos() {
      return this.pos;
   }
   public int getEnchantRow() {
      return this.enchantRow;
   }
   public int getPower() {
      return this.power;
   }
   public net.minecraft.world.item.ItemStack getItem() {
      return (net.minecraft.world.item.ItemStack)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.item.ItemStack.class, this, EnchantmentLevelSetEvent.class, "net/neoforged/neoforge/event/enchanting/EnchantmentLevelSetEvent", "getItem");
   }
   public int getOriginalLevel() {
      return this.originalLevel;
   }
   public int getEnchantLevel() {
      return this.enchantLevel;
   }
   public void setEnchantLevel(int p0) {
      this.enchantLevel = p0;
   }
}
