package dev.neobridge.compat;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.neoforged.neoforge.common.world.chunk.ForcedChunkManager.TicketTracker;

/** O que o NeoForge acrescenta as classes do jogo para um mod manter chunks carregados (ForcedChunkMixins). */
public final class ForcedChunks {
   private ForcedChunks() {
   }

   public interface Saved {
      TicketTracker<BlockPos> getBlockForcedChunks();

      TicketTracker<UUID> getEntityForcedChunks();
   }

   public interface Tickets {
      <T> void addRegionTicket(TicketType<T> type, ChunkPos pos, int distance, T value, boolean forceTicks);

      <T> void removeRegionTicket(TicketType<T> type, ChunkPos pos, int distance, T value, boolean forceTicks);
   }
}
