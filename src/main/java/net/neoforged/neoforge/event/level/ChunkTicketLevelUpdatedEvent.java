package net.neoforged.neoforge.event.level;

import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.bus.api.Event;

/** O nivel de ticket de um chunk mudou: as redes de cabos do Mekanism usam-no para saber o que esta acessivel. */
public class ChunkTicketLevelUpdatedEvent extends Event {
   private final ServerLevel level;
   private final long chunkPos;
   private final int oldTicketLevel;
   private final int newTicketLevel;
   private final ChunkHolder chunkHolder;

   public ChunkTicketLevelUpdatedEvent(ServerLevel level, long chunkPos, int oldTicketLevel, int newTicketLevel, ChunkHolder chunkHolder) {
      this.level = level;
      this.chunkPos = chunkPos;
      this.oldTicketLevel = oldTicketLevel;
      this.newTicketLevel = newTicketLevel;
      this.chunkHolder = chunkHolder;
   }

   public ServerLevel getLevel() {
      return this.level;
   }

   public long getChunkPos() {
      return this.chunkPos;
   }

   public int getOldTicketLevel() {
      return this.oldTicketLevel;
   }

   public int getNewTicketLevel() {
      return this.newTicketLevel;
   }

   public ChunkHolder getChunkHolder() {
      return this.chunkHolder;
   }
}
