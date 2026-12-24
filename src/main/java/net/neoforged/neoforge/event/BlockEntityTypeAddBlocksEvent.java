package net.neoforged.neoforge.event;

public class BlockEntityTypeAddBlocksEvent extends net.neoforged.bus.api.Event implements net.neoforged.fml.event.IModBusEvent {
   private java.util.function.Function<net.minecraft.world.level.block.entity.BlockEntityType<?>, ? extends java.lang.Class<?>> memoizedCommonSuperClass;
   public BlockEntityTypeAddBlocksEvent() {
      this.memoizedCommonSuperClass = null;
   }
   public void modify(net.minecraft.world.level.block.entity.BlockEntityType<?> p0, net.minecraft.world.level.block.Block... p1) {
   }
   public void modify(net.minecraft.resources.ResourceKey<net.minecraft.world.level.block.entity.BlockEntityType<?>> p0, net.minecraft.world.level.block.Block... p1) {
   }
   public void modify(java.util.function.BiPredicate<net.minecraft.resources.ResourceKey<net.minecraft.world.level.block.entity.BlockEntityType<?>>, net.minecraft.world.level.block.entity.BlockEntityType<?>> p0, net.minecraft.world.level.block.Block... p1) {
   }
   private void addValidBlock(net.minecraft.world.level.block.Block p0, java.lang.Class<?> p1, java.util.Set<net.minecraft.world.level.block.Block> p2) {
   }
   private java.lang.Class<?> getCommonSuperClassForExistingValidBlocks(java.util.Set<net.minecraft.world.level.block.Block> p0) {
      return (java.lang.Class<?>)dev.neobridge.runtime.LateLink.stub(java.lang.Class.class, this, BlockEntityTypeAddBlocksEvent.class, "net/neoforged/neoforge/event/BlockEntityTypeAddBlocksEvent", "getCommonSuperClassForExistingValidBlocks");
   }
   private static java.lang.Class<?> findClosestCommonSuper(java.lang.Class<?> p0, java.lang.Class<?> p1) {
      return (java.lang.Class<?>)dev.neobridge.runtime.LateLink.stub(java.lang.Class.class, null, BlockEntityTypeAddBlocksEvent.class, "net/neoforged/neoforge/event/BlockEntityTypeAddBlocksEvent", "findClosestCommonSuper");
   }
}
