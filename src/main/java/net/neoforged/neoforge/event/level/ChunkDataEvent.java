/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.event.level;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.status.ChunkType;

/** Disparado ao ler e gravar o NBT de um chunk (ver ChunkDataEventsMixin): os mods guardam ali dados proprios. */
public abstract class ChunkDataEvent extends ChunkEvent {
   private final CompoundTag data;

   public ChunkDataEvent(ChunkAccess chunk, CompoundTag data) {
      super(chunk);
      this.data = data;
   }

   public ChunkDataEvent(ChunkAccess chunk, LevelAccessor level, CompoundTag data) {
      super(chunk, level);
      this.data = data;
   }

   public CompoundTag getData() {
      return this.data;
   }

   public static class Load extends ChunkDataEvent {
      private final ChunkType type;

      public Load(ChunkAccess chunk, CompoundTag data, ChunkType type) {
         super(chunk, data);
         this.type = type;
      }

      public Load(ChunkAccess chunk, LevelAccessor level, CompoundTag data, ChunkType type) {
         super(chunk, level, data);
         this.type = type;
      }

      public ChunkType getType() {
         return this.type;
      }
   }

   public static class Save extends ChunkDataEvent {
      public Save(ChunkAccess chunk, LevelAccessor level, CompoundTag data) {
         super(chunk, level, data);
      }
   }
}
