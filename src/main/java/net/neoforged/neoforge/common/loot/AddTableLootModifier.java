package net.neoforged.neoforge.common.loot;

public class AddTableLootModifier extends net.neoforged.neoforge.common.loot.LootModifier {
   public static final com.mojang.serialization.MapCodec<net.neoforged.neoforge.common.loot.AddTableLootModifier> CODEC = null;
   private net.minecraft.resources.ResourceKey<net.minecraft.world.level.storage.loot.LootTable> table;
   public AddTableLootModifier(net.minecraft.world.level.storage.loot.predicates.LootItemCondition[] p0, net.minecraft.resources.ResourceKey<net.minecraft.world.level.storage.loot.LootTable> p1) {
      super((net.minecraft.world.level.storage.loot.predicates.LootItemCondition[])null);
      this.table = p1;
   }
   public net.minecraft.resources.ResourceKey<net.minecraft.world.level.storage.loot.LootTable> table() {
      return (net.minecraft.resources.ResourceKey<net.minecraft.world.level.storage.loot.LootTable>)dev.neobridge.runtime.LateLink.stub(net.minecraft.resources.ResourceKey.class, this, AddTableLootModifier.class, "net/neoforged/neoforge/common/loot/AddTableLootModifier", "table");
   }
   protected it.unimi.dsi.fastutil.objects.ObjectArrayList<net.minecraft.world.item.ItemStack> doApply(it.unimi.dsi.fastutil.objects.ObjectArrayList<net.minecraft.world.item.ItemStack> p0, net.minecraft.world.level.storage.loot.LootContext p1) {
      return (it.unimi.dsi.fastutil.objects.ObjectArrayList<net.minecraft.world.item.ItemStack>)dev.neobridge.runtime.LateLink.stub(it.unimi.dsi.fastutil.objects.ObjectArrayList.class, this, AddTableLootModifier.class, "net/neoforged/neoforge/common/loot/AddTableLootModifier", "doApply");
   }
   public com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.common.loot.IGlobalLootModifier> codec() {
      return (com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.common.loot.IGlobalLootModifier>)dev.neobridge.runtime.LateLink.stub(com.mojang.serialization.MapCodec.class, this, AddTableLootModifier.class, "net/neoforged/neoforge/common/loot/AddTableLootModifier", "codec");
   }
}
