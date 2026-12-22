package net.neoforged.neoforge.common.world.chunk;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;

/** Carregamento forcado de chunks: usa o setChunkForced vanilla (o mesmo do comando /forceload). */
public record TicketController(ResourceLocation id, LoadingValidationCallback callback) {
   public TicketController(ResourceLocation id) {
      this(id, null);
   }

   public boolean forceChunk(ServerLevel level, BlockPos owner, int chunkX, int chunkZ, boolean add, boolean ticking) {
      return level.setChunkForced(chunkX, chunkZ, add);
   }

   public boolean forceChunk(ServerLevel level, Entity owner, int chunkX, int chunkZ, boolean add, boolean ticking) {
      return level.setChunkForced(chunkX, chunkZ, add);
   }

   public boolean forceChunk(ServerLevel level, UUID owner, int chunkX, int chunkZ, boolean add, boolean ticking) {
      return level.setChunkForced(chunkX, chunkZ, add);
   }
}
