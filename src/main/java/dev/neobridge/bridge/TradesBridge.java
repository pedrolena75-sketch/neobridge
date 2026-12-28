package dev.neobridge.bridge;

import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import dev.neobridge.NeoBridge;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;

/** VillagerTradesEvent/WandererTradesEvent: as listas editadas pelos mods sao gravadas de volta nas tabelas vanilla. */
public final class TradesBridge {
   private static boolean applied;

   private TradesBridge() {
   }

   public static synchronized void apply(MinecraftServer server) {
      if (applied) {
         return;
      }

      applied = true;
      dev.neobridge.event.BridgeEventBus bus = (dev.neobridge.event.BridgeEventBus)NeoForge.EVENT_BUS;
      if (bus.hasListeners(VillagerTradesEvent.class)) {
         for (VillagerProfession profession : BuiltInRegistries.VILLAGER_PROFESSION) {
            Int2ObjectMap<VillagerTrades.ItemListing[]> current = VillagerTrades.TRADES.getOrDefault(profession, new Int2ObjectOpenHashMap<>());
            Int2ObjectMap<List<VillagerTrades.ItemListing>> lists = new Int2ObjectOpenHashMap<>();
            for (int level = 1; level <= 5; level++) {
               VillagerTrades.ItemListing[] arr = current.get(level);
               lists.put(level, arr == null ? new ArrayList<>() : new ArrayList<>(Arrays.asList(arr)));
            }

            bus.post(new VillagerTradesEvent(lists, profession, server.registryAccess()));
            Int2ObjectMap<VillagerTrades.ItemListing[]> updated = new Int2ObjectOpenHashMap<>();
            lists.forEach((level, list) -> updated.put(level.intValue(), listings(list, profession.name())));
            VillagerTrades.TRADES.put(profession, updated);
         }
      }

      if (bus.hasListeners(WandererTradesEvent.class)) {
         List<VillagerTrades.ItemListing> generic = new ArrayList<>(Arrays.asList(VillagerTrades.WANDERING_TRADER_TRADES.getOrDefault(1, new VillagerTrades.ItemListing[0])));
         List<VillagerTrades.ItemListing> rare = new ArrayList<>(Arrays.asList(VillagerTrades.WANDERING_TRADER_TRADES.getOrDefault(2, new VillagerTrades.ItemListing[0])));
         bus.post(new WandererTradesEvent(generic, rare, server.registryAccess()));
         VillagerTrades.WANDERING_TRADER_TRADES.put(1, listings(generic, "wandering_trader"));
         VillagerTrades.WANDERING_TRADER_TRADES.put(2, listings(rare, "wandering_trader"));
      }
   }

   /**
    * Os genericos nao impedem um mod de juntar um objeto que nao e uma troca (ex.: uma classe vazia do EventStubs), e o
    * ArrayStoreException deitava o servidor abaixo ao arrancar. List&lt;?&gt; para o filtro nao fazer cast antes de testar.
    */
   private static VillagerTrades.ItemListing[] listings(List<?> list, String trader) {
      VillagerTrades.ItemListing[] valid = list.stream().filter(VillagerTrades.ItemListing.class::isInstance).toArray(VillagerTrades.ItemListing[]::new);
      if (valid.length < list.size()) {
         NeoBridge.LOG.warn("Trocas de {}: {} entrada(s) nao sao trocas e ficaram de fora", trader, list.size() - valid.length);
      }

      return valid;
   }
}
