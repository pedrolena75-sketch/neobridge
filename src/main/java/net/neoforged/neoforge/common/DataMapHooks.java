package net.neoforged.neoforge.common;

public class DataMapHooks {
   public static boolean didHaveToFallbackToVanillaMaps;
   private static final java.util.Map<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.Block> INVERSE_OXIDIZABLES_DATAMAP_INTERNAL = new java.util.concurrent.ConcurrentHashMap<>();
   private static final java.util.Map<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.Block> INVERSE_WAXABLES_DATAMAP_INTERNAL = new java.util.concurrent.ConcurrentHashMap<>();
   public static final java.util.Map<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.Block> INVERSE_OXIDIZABLES_DATAMAP = java.util.Collections.unmodifiableMap(INVERSE_OXIDIZABLES_DATAMAP_INTERNAL);
   public static final java.util.Map<net.minecraft.world.level.block.Block, net.minecraft.world.level.block.Block> INVERSE_WAXABLES_DATAMAP = java.util.Collections.unmodifiableMap(INVERSE_WAXABLES_DATAMAP_INTERNAL);
   public DataMapHooks() {
   }
   public static net.minecraft.world.level.block.Block getNextOxidizedStage(net.minecraft.world.level.block.Block p0) {
      var data = dev.neobridge.registry.DataMapLoader.get(net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps.OXIDIZABLES, p0.builtInRegistryHolder());
      return data != null ? data.nextOxidationStage() : net.minecraft.world.level.block.WeatheringCopper.NEXT_BY_BLOCK.get().get(p0);
   }
   public static net.minecraft.world.level.block.Block getPreviousOxidizedStage(net.minecraft.world.level.block.Block p0) {
      return INVERSE_OXIDIZABLES_DATAMAP.getOrDefault(p0, net.minecraft.world.level.block.WeatheringCopper.PREVIOUS_BY_BLOCK.get().get(p0));
   }
   public static net.minecraft.world.level.block.Block getBlockWaxed(net.minecraft.world.level.block.Block p0) {
      var data = dev.neobridge.registry.DataMapLoader.get(net.neoforged.neoforge.registries.datamaps.builtin.NeoForgeDataMaps.WAXABLES, p0.builtInRegistryHolder());
      return data != null ? data.waxed() : net.minecraft.world.item.HoneycombItem.WAXABLES.get().get(p0);
   }
   public static net.minecraft.world.level.block.Block getBlockUnwaxed(net.minecraft.world.level.block.Block p0) {
      return INVERSE_WAXABLES_DATAMAP.getOrDefault(p0, net.minecraft.world.item.HoneycombItem.WAX_OFF_BY_BLOCK.get().get(p0));
   }
   static void onDataMapsUpdated(net.neoforged.neoforge.registries.datamaps.DataMapsUpdatedEvent p0) {
      p0.ifRegistry(net.minecraft.core.registries.Registries.BLOCK, registry -> {
         INVERSE_OXIDIZABLES_DATAMAP_INTERNAL.clear();
         INVERSE_WAXABLES_DATAMAP_INTERNAL.clear();
         registry.holders().forEach(holder -> {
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
