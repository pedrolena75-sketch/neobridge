package dev.neobridge.mixin.ext;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import dev.neobridge.compat.ForcedChunks;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.DistanceManager;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.TicketType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.ForcedChunksSavedData;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.common.world.chunk.ForcedChunkManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Chunks presos por mods (TicketController): guardar no mundo, repor ao arrancar e dar-lhes os ticks. */
public final class ForcedChunkMixins {
   private ForcedChunkMixins() {
   }
   @Mixin(ForcedChunksSavedData.class)
   public abstract static class Saved implements ForcedChunks.Saved {
      @Unique
      private ForcedChunkManager.TicketTracker<BlockPos> neobridge$blocks;
      @Unique
      private ForcedChunkManager.TicketTracker<UUID> neobridge$entities;

      @Override
      public ForcedChunkManager.TicketTracker<BlockPos> getBlockForcedChunks() {
         return this.neobridge$blocks == null ? this.neobridge$blocks = new ForcedChunkManager.TicketTracker<>() : this.neobridge$blocks;
      }

      @Override
      public ForcedChunkManager.TicketTracker<UUID> getEntityForcedChunks() {
         return this.neobridge$entities == null ? this.neobridge$entities = new ForcedChunkManager.TicketTracker<>() : this.neobridge$entities;
      }

      @Inject(method = "load", at = @At("RETURN"))
      private static void neobridge$load(CompoundTag tag, HolderLookup.Provider registries, CallbackInfoReturnable<ForcedChunksSavedData> cir) {
         ForcedChunks.Saved data = (ForcedChunks.Saved)cir.getReturnValue();
         ForcedChunkManager.readModForcedChunks(tag, data.getBlockForcedChunks(), data.getEntityForcedChunks());
      }

      @Inject(method = "save", at = @At("RETURN"))
      private void neobridge$save(CompoundTag tag, HolderLookup.Provider registries, CallbackInfoReturnable<CompoundTag> cir) {
         ForcedChunkManager.writeModForcedChunks(tag, this.getBlockForcedChunks(), this.getEntityForcedChunks());
      }
   }

   /** Bilhetes "forceTicks": o chunk recebe os ticks todos mesmo sem jogadores por perto. */
   @Mixin(ServerChunkCache.class)
   public abstract static class Cache implements ForcedChunks.Tickets {
      @Shadow
      @Final
      private DistanceManager distanceManager;
      @Shadow
      @Final
      public ChunkMap chunkMap;
      @Unique
      private final Map<Long, Set<Object>> neobridge$forced = new HashMap<>();

      @Override
      public <T> void addRegionTicket(TicketType<T> type, ChunkPos pos, int distance, T value, boolean forceTicks) {
         this.distanceManager.addRegionTicket(type, pos, distance, value);
         if (forceTicks) {
            this.neobridge$forced.computeIfAbsent(pos.toLong(), key -> new HashSet<>()).add(List.of(type, distance, value));
         }
      }

      @Override
      public <T> void removeRegionTicket(TicketType<T> type, ChunkPos pos, int distance, T value, boolean forceTicks) {
         this.distanceManager.removeRegionTicket(type, pos, distance, value);
         if (forceTicks) {
            this.neobridge$forced.computeIfPresent(pos.toLong(), (key, tickets) -> tickets.remove(List.of(type, distance, value)) && tickets.isEmpty() ? null : tickets);
         }
      }

      @Inject(method = "collectTickingChunks", at = @At("TAIL"))
      private void neobridge$forcedChunks(List<LevelChunk> chunks, CallbackInfo ci) {
         if (!this.neobridge$forced.isEmpty()) {
            chunks.removeIf(chunk -> this.neobridge$forced.containsKey(chunk.getPos().toLong()));
            for (long pos : this.neobridge$forced.keySet()) {
               ChunkHolder holder = this.chunkMap.getVisibleChunkIfPresent(pos);
               LevelChunk chunk = holder == null ? null : holder.getTickingChunk();
               if (chunk != null) {
                  chunks.add(chunk);
               }
            }
         }
      }
   }

   /** Um mundo sem jogadores continua a andar enquanto houver chunks presos por mods. */
   @Mixin(ServerLevel.class)
   public abstract static class Level {
      @ModifyExpressionValue(method = "tick(Ljava/util/function/BooleanSupplier;)V", at = @At(value = "INVOKE", target = "Lit/unimi/dsi/fastutil/longs/LongSet;isEmpty()Z"))
      private boolean neobridge$modChunks(boolean empty) {
         return empty && !ForcedChunkManager.hasForcedChunks((ServerLevel)(Object)this);
      }
   }
}
