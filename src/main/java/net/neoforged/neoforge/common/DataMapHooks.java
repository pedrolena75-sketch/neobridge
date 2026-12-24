package net.neoforged.neoforge.common;

public class DataMapHooks {
   public static boolean didHaveToFallbackToVanillaMaps;
   private static final java.util.Map<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.Block> INVERSE_OXIDIZABLES_DATAMAP_INTERNAL = null;
   private static final java.util.Map<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.Block> INVERSE_WAXABLES_DATAMAP_INTERNAL = null;
   public static final java.util.Map<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.Block> INVERSE_OXIDIZABLES_DATAMAP = null;
   public static final java.util.Map<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.Block> INVERSE_WAXABLES_DATAMAP = null;
   public DataMapHooks() {
   }
   public static net.minecraft.world.level.block.Block getNextOxidizedStage(net.minecraft.world.level.block.Block p0) {
      return null;
   }
   public static net.minecraft.world.level.block.Block getPreviousOxidizedStage(net.minecraft.world.level.block.Block p0) {
      return null;
   }
   public static net.minecraft.world.level.block.Block getBlockWaxed(net.minecraft.world.level.block.Block p0) {
      return null;
   }
   public static net.minecraft.world.level.block.Block getBlockUnwaxed(net.minecraft.world.level.block.Block p0) {
      return null;
   }
   static void onDataMapsUpdated(net.neoforged.neoforge.registries.datamaps.DataMapsUpdatedEvent p0) {
   }
}
