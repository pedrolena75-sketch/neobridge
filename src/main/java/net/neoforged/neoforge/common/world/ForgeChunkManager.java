/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.common.world;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.common.world.chunk.TicketController;

/** O do Forge, por cima do TicketController do NeoForge: um por mod. */
public class ForgeChunkManager {
   private static final Map<String, TicketController> CONTROLLERS = new ConcurrentHashMap<>();

   private static TicketController of(String modId) {
      return CONTROLLERS.computeIfAbsent(modId, id -> new TicketController(ResourceLocation.fromNamespaceAndPath(id, "forge_chunks")));
   }

   public static boolean hasForcedChunks(ServerLevel level) {
      return !level.getForcedChunks().isEmpty();
   }

   public static boolean forceChunk(ServerLevel level, String modId, BlockPos owner, int chunkX, int chunkZ, boolean add, boolean ticking) {
      return of(modId).forceChunk(level, owner, chunkX, chunkZ, add, ticking);
   }

   public static boolean forceChunk(ServerLevel level, String modId, Entity owner, int chunkX, int chunkZ, boolean add, boolean ticking) {
      return of(modId).forceChunk(level, owner, chunkX, chunkZ, add, ticking);
   }

   public static boolean forceChunk(ServerLevel level, String modId, UUID owner, int chunkX, int chunkZ, boolean add, boolean ticking) {
      return of(modId).forceChunk(level, owner, chunkX, chunkZ, add, ticking);
   }
}
