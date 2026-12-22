package net.neoforged.neoforge.event.village;

import java.util.List;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.entity.npc.VillagerTrades;
import net.neoforged.bus.api.Event;

public class WandererTradesEvent extends Event {
   protected List<VillagerTrades.ItemListing> buying;
   protected List<VillagerTrades.ItemListing> rare;
   private final RegistryAccess registryAccess;

   public WandererTradesEvent(List<VillagerTrades.ItemListing> buying, List<VillagerTrades.ItemListing> rare, RegistryAccess registryAccess) {
      this.buying = buying;
      this.rare = rare;
      this.registryAccess = registryAccess;
   }

   public List<VillagerTrades.ItemListing> getGenericTrades() {
      return this.buying;
   }

   public List<VillagerTrades.ItemListing> getRareTrades() {
      return this.rare;
   }

   public RegistryAccess getRegistryAccess() {
      return this.registryAccess;
   }
}
