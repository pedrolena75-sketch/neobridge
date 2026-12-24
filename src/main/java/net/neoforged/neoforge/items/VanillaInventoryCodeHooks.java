package net.neoforged.neoforge.items;

public class VanillaInventoryCodeHooks {
   public VanillaInventoryCodeHooks() {
   }
   public static java.lang.Boolean extractHook(net.minecraft.world.level.Level p0, net.minecraft.world.level.block.entity.Hopper p1) {
      return (java.lang.Boolean)dev.neobridge.runtime.LateLink.stub(java.lang.Boolean.class, null, VanillaInventoryCodeHooks.class, "net/neoforged/neoforge/items/VanillaInventoryCodeHooks", "extractHook");
   }
   public static boolean dropperInsertHook(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.entity.DispenserBlockEntity p2, int p3, net.minecraft.world.item.ItemStack p4) {
      return false;
   }
   public static boolean insertHook(net.minecraft.world.level.block.entity.HopperBlockEntity p0) {
      return false;
   }
   public static net.minecraft.world.item.ItemStack insertCrafterOutput(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.block.entity.CrafterBlockEntity p2, net.minecraft.world.item.ItemStack p3) {
      return (net.minecraft.world.item.ItemStack)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.item.ItemStack.class, null, VanillaInventoryCodeHooks.class, "net/neoforged/neoforge/items/VanillaInventoryCodeHooks", "insertCrafterOutput");
   }
   private static net.minecraft.world.item.ItemStack putStackInInventoryAllSlots(net.minecraft.world.level.block.entity.BlockEntity p0, java.lang.Object p1, net.neoforged.neoforge.items.IItemHandler p2, net.minecraft.world.item.ItemStack p3) {
      return (net.minecraft.world.item.ItemStack)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.item.ItemStack.class, null, VanillaInventoryCodeHooks.class, "net/neoforged/neoforge/items/VanillaInventoryCodeHooks", "putStackInInventoryAllSlots");
   }
   private static net.minecraft.world.item.ItemStack insertStack(net.minecraft.world.level.block.entity.BlockEntity p0, java.lang.Object p1, net.neoforged.neoforge.items.IItemHandler p2, net.minecraft.world.item.ItemStack p3, int p4) {
      return (net.minecraft.world.item.ItemStack)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.item.ItemStack.class, null, VanillaInventoryCodeHooks.class, "net/neoforged/neoforge/items/VanillaInventoryCodeHooks", "insertStack");
   }
   private static boolean isFull(net.neoforged.neoforge.items.IItemHandler p0) {
      return false;
   }
   private static boolean isEmpty(net.neoforged.neoforge.items.IItemHandler p0) {
      return false;
   }
   private static java.util.Optional<org.apache.commons.lang3.tuple.Pair<net.neoforged.neoforge.items.IItemHandler, java.lang.Object>> getAttachedItemHandler(net.minecraft.world.level.Level p0, net.minecraft.core.BlockPos p1, net.minecraft.core.Direction p2) {
      return (java.util.Optional<org.apache.commons.lang3.tuple.Pair<net.neoforged.neoforge.items.IItemHandler, java.lang.Object>>)dev.neobridge.runtime.LateLink.stub(java.util.Optional.class, null, VanillaInventoryCodeHooks.class, "net/neoforged/neoforge/items/VanillaInventoryCodeHooks", "getAttachedItemHandler");
   }
   private static java.util.Optional<org.apache.commons.lang3.tuple.Pair<net.neoforged.neoforge.items.IItemHandler, java.lang.Object>> getSourceItemHandler(net.minecraft.world.level.Level p0, net.minecraft.world.level.block.entity.Hopper p1) {
      return (java.util.Optional<org.apache.commons.lang3.tuple.Pair<net.neoforged.neoforge.items.IItemHandler, java.lang.Object>>)dev.neobridge.runtime.LateLink.stub(java.util.Optional.class, null, VanillaInventoryCodeHooks.class, "net/neoforged/neoforge/items/VanillaInventoryCodeHooks", "getSourceItemHandler");
   }
   private static java.util.Optional<org.apache.commons.lang3.tuple.Pair<net.neoforged.neoforge.items.IItemHandler, java.lang.Object>> getItemHandlerAt(net.minecraft.world.level.Level p0, double p1, double p2, double p3, net.minecraft.core.Direction p4) {
      return (java.util.Optional<org.apache.commons.lang3.tuple.Pair<net.neoforged.neoforge.items.IItemHandler, java.lang.Object>>)dev.neobridge.runtime.LateLink.stub(java.util.Optional.class, null, VanillaInventoryCodeHooks.class, "net/neoforged/neoforge/items/VanillaInventoryCodeHooks", "getItemHandlerAt");
   }
}
