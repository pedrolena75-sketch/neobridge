/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.event.level;

import net.minecraft.world.level.chunk.ChunkAccess;

public abstract class ChunkEvent extends LevelEvent {
   private final ChunkAccess chunk;

   public ChunkEvent(ChunkAccess chunk) {
      super(chunk instanceof net.minecraft.world.level.chunk.LevelChunk lc ? lc.getLevel() : null);
      this.chunk = chunk;
   }

   public ChunkEvent(ChunkAccess chunk, net.minecraft.world.level.LevelAccessor level) {
      super(level);
      this.chunk = chunk;
   }

   public ChunkAccess getChunk() {
      return this.chunk;
   }

   public static class Load extends ChunkEvent {
      private final boolean newChunk;

      public Load(net.minecraft.world.level.chunk.LevelChunk chunk, boolean newChunk) {
         this((ChunkAccess)chunk, newChunk);
      }

      public Load(ChunkAccess chunk, boolean newChunk) {
         super(chunk);
         this.newChunk = newChunk;
      }

      public boolean isNewChunk() {
         return this.newChunk;
      }
   }

   public static class Unload extends ChunkEvent {
      public Unload(net.minecraft.world.level.chunk.LevelChunk chunk) {
         this((ChunkAccess)chunk);
      }

      public Unload(ChunkAccess chunk) {
         super(chunk);
      }
   }
}
