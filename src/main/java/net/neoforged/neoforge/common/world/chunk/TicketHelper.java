package net.neoforged.neoforge.common.world.chunk;

import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;

// O NeoBridge nao persiste tickets entre sessoes; ao carregar o mundo nao ha tickets antigos a validar.
public class TicketHelper {
   private final Map<BlockPos, TicketSet> blockTickets = Map.of();
   private final Map<UUID, TicketSet> entityTickets = Map.of();

   public Map<BlockPos, TicketSet> getBlockTickets() {
      return this.blockTickets;
   }

   public Map<UUID, TicketSet> getEntityTickets() {
      return this.entityTickets;
   }

   public void removeAllTickets(BlockPos owner) {
   }

   public void removeAllTickets(UUID owner) {
   }

   public void removeTicket(BlockPos owner, long chunk, boolean ticking) {
   }

   public void removeTicket(UUID owner, long chunk, boolean ticking) {
   }
}
