package dev.neobridge.mixin;

import dev.neobridge.event.BridgeEventBus;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkLevel;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ImposterProtoChunk;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.status.ChunkType;
import net.minecraft.world.level.chunk.storage.ChunkSerializer;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.ChunkDataEvent;
import net.neoforged.neoforge.event.level.ChunkTicketLevelUpdatedEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public final class ChunkEventsMixins {
   private ChunkEventsMixins() {
   }

   @Mixin(ChunkSerializer.class)
   public abstract static class Data {
      @Inject(method = "read", at = @At("RETURN"))
      private static void neobridge$load(
         ServerLevel level, PoiManager poi, RegionStorageInfo info, ChunkPos pos, CompoundTag tag, CallbackInfoReturnable<ProtoChunk> cir
      ) {
         BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
         if (bus.hasListeners(ChunkDataEvent.Load.class)) {
            ProtoChunk chunk = cir.getReturnValue();
            bus.post(new ChunkDataEvent.Load(chunk, level, tag, chunk instanceof ImposterProtoChunk ? ChunkType.LEVELCHUNK : ChunkType.PROTOCHUNK));
         }
      }

      @Inject(method = "write", at = @At("RETURN"))
      private static void neobridge$save(ServerLevel level, ChunkAccess chunk, CallbackInfoReturnable<CompoundTag> cir) {
         BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
         if (bus.hasListeners(ChunkDataEvent.Save.class)) {
            bus.post(new ChunkDataEvent.Save(chunk, level, cir.getReturnValue()));
         }
      }
   }

   @Mixin(ChunkMap.class)
   public abstract static class Tickets {
      @Shadow
      @Final
      ServerLevel level;

      @Inject(method = "updateChunkScheduling", at = @At("RETURN"))
      private void neobridge$ticketLevel(long pos, int newLevel, ChunkHolder holder, int oldLevel, CallbackInfoReturnable<ChunkHolder> cir) {
         if (oldLevel != newLevel && (ChunkLevel.isLoaded(oldLevel) || ChunkLevel.isLoaded(newLevel))) {
            BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
            if (bus.hasListeners(ChunkTicketLevelUpdatedEvent.class)) {
               bus.post(new ChunkTicketLevelUpdatedEvent(this.level, pos, oldLevel, newLevel, cir.getReturnValue()));
            }
         }
      }
   }
}
