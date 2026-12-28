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
      return (net.minecraft.world.level.block.Block)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.level.block.Block.class, null, DataMapHooks.class, "net/neoforged/neoforge/common/DataMapHooks", "getNextOxidizedStage");
   }
   public static net.minecraft.world.level.block.Block getPreviousOxidizedStage(net.minecraft.world.level.block.Block p0) {
      return (net.minecraft.world.level.block.Block)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.level.block.Block.class, null, DataMapHooks.class, "net/neoforged/neoforge/common/DataMapHooks", "getPreviousOxidizedStage");
   }
   public static net.minecraft.world.level.block.Block getBlockWaxed(net.minecraft.world.level.block.Block p0) {
      return (net.minecraft.world.level.block.Block)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.level.block.Block.class, null, DataMapHooks.class, "net/neoforged/neoforge/common/DataMapHooks", "getBlockWaxed");
   }
   public static net.minecraft.world.level.block.Block getBlockUnwaxed(net.minecraft.world.level.block.Block p0) {
      return (net.minecraft.world.level.block.Block)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.level.block.Block.class, null, DataMapHooks.class, "net/neoforged/neoforge/common/DataMapHooks", "getBlockUnwaxed");
   }
   static void onDataMapsUpdated(net.neoforged.neoforge.registries.datamaps.DataMapsUpdatedEvent p0) {
      p0.ifRegistry(net.minecraft.core.registries.Registries.BLOCK, registry -> {
         INVERSE_OXIDIZABLES_DATAMAP_INTERNAL.clear();
         INVERSE_WAXABLES_DATAMAP_INTERNAL.clear();
         registry.listElements().forEach(holder -> {
            var oxidizable = dev.neobridge.registry.DataMapLoader.get(net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps.OXIDIZABLES, holder);
            if (oxidizable != null) {
               INVERSE_OXIDIZABLES_DATAMAP_INTERNAL.put(oxidizable.nextOxidationStage(), holder.value());
            }
            var waxable = dev.neobridge.registry.DataMapLoader.get(net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps.WAXABLES, holder);
            if (waxable != null) {
               INVERSE_WAXABLES_DATAMAP_INTERNAL.put(waxable.waxed(), holder.value());
            }
         });
      });
   }
}
