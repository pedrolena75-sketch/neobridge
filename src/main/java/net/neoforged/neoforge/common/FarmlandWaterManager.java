/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common;

import com.google.common.base.Preconditions;
import java.util.Map;
import java.util.WeakHashMap;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.ticket.AABBTicket;
import net.neoforged.neoforge.common.ticket.ChunkTicketManager;
import net.neoforged.neoforge.common.ticket.ITicketManager;
import net.neoforged.neoforge.common.ticket.SimpleTicket;

/**
 * Zonas que contam como agua para a terra lavrada (aspersores). Ver FarmBlockWaterMixin.
 *
 * <p>Quem guarda o ticket vivo e o mod: aqui so ha referencias fracas, e largar o ticket acaba com a rega.
 */
public class FarmlandWaterManager {
   private static final Map<LevelReader, Map<ChunkPos, ChunkTicketManager<Vec3>>> customWaterHandler = new WeakHashMap<>();

   public FarmlandWaterManager() {
   }

   @SuppressWarnings("unchecked")
   public static synchronized <T extends SimpleTicket<Vec3>> T addCustomTicket(Level level, T ticket, ChunkPos masterChunk, ChunkPos... additionalChunks) {
      Preconditions.checkArgument(!level.isClientSide, "A rega e so do lado do servidor");
      Map<ChunkPos, ChunkTicketManager<Vec3>> chunks = customWaterHandler.computeIfAbsent(level, l -> new ConcurrentHashMap<>());
      ITicketManager<Vec3>[] additional = new ITicketManager[additionalChunks.length];
      for (int i = 0; i < additional.length; i++) {
         additional[i] = chunks.computeIfAbsent(additionalChunks[i], ChunkTicketManager::new);
      }
      ticket.setManager(chunks.computeIfAbsent(masterChunk, ChunkTicketManager::new), additional);
      ticket.validate();
      return ticket;
   }

   public static AABBTicket addAABBTicket(Level level, AABB aabb) {
      ChunkPos master = new ChunkPos(BlockPos.containing(aabb.getCenter()));
      ChunkPos[] others = ChunkPos.rangeClosed(
            new ChunkPos(SectionPos.posToSectionCoord(aabb.minX), SectionPos.posToSectionCoord(aabb.minZ)),
            new ChunkPos(SectionPos.posToSectionCoord(aabb.maxX), SectionPos.posToSectionCoord(aabb.maxZ))
         )
         .filter(pos -> !pos.equals(master))
         .toArray(ChunkPos[]::new);
      return addCustomTicket(level, new AABBTicket(aabb), master, others);
   }

   public static synchronized boolean hasBlockWaterTicket(LevelReader level, BlockPos pos) {
      Map<ChunkPos, ChunkTicketManager<Vec3>> chunks = customWaterHandler.get(level);
      ChunkTicketManager<Vec3> tickets = chunks == null ? null : chunks.get(new ChunkPos(pos));
      if (tickets == null) {
         return false;
      }
      Vec3 center = Vec3.atCenterOf(pos);
      return tickets.getTickets().stream().anyMatch(ticket -> ticket.matches(center));
   }

   static synchronized void removeTickets(ChunkAccess chunk) {
      Map<ChunkPos, ChunkTicketManager<Vec3>> chunks = chunk instanceof LevelChunk levelChunk ? customWaterHandler.get(levelChunk.getLevel()) : null;
      ChunkTicketManager<Vec3> tickets = chunks == null ? null : chunks.get(chunk.getPos());
      if (tickets != null) {
         tickets.getTickets().removeIf(ticket -> ticket.unload(tickets));
         if (tickets.getTickets().isEmpty()) {
            chunks.remove(chunk.getPos());
         }
      }
   }
}
