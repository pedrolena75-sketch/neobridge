package dev.neobridge.mixin;

import net.neoforged.neoforge.common.world.LevelChunkAuxiliaryLightManager;
import net.neoforged.neoforge.common.world.AuxiliaryLightManager;
import net.neoforged.neoforge.common.extensions.IBlockGetterExtension;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.nbt.Tag;
import net.minecraft.nbt.ListTag;
import dev.neobridge.attachment.NeoForgeWorldData;
import dev.neobridge.event.BridgeEventBus;
import dev.neobridge.ext.DadosDoChunk;
import net.minecraft.core.RegistryAccess;
import net.minecraft.world.level.LevelHeightAccessor;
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
import net.minecraft.world.level.chunk.storage.SerializableChunkData;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.ChunkDataEvent;
import net.neoforged.neoforge.event.level.ChunkTicketLevelUpdatedEvent;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

public final class ChunkEventsMixins {
   private ChunkEventsMixins() {
   }

   @Mixin(SerializableChunkData.class)
   public abstract static class Data implements DadosDoChunk {
      @Unique
      private CompoundTag neobridge$tag;
      @Unique
      private ServerLevel neobridge$level;
      @Unique
      private ChunkAccess neobridge$chunk;

      @Override
      public void neobridge$guarda(CompoundTag tag, ServerLevel level, ChunkAccess chunk) {
         this.neobridge$tag = tag;
         this.neobridge$level = level;
         this.neobridge$chunk = chunk;
      }

      @Override
      public CompoundTag neobridge$tag() {
         return this.neobridge$tag;
      }

      @Override
      public ServerLevel neobridge$level() {
         return this.neobridge$level;
      }

      @Override
      public ChunkAccess neobridge$chunk() {
         return this.neobridge$chunk;
      }

      /** Antes do Fabric, que daqui so leva os dados com o nome dele. */
      @ModifyVariable(method = "parse", at = @At("HEAD"), argsOnly = true)
      private static CompoundTag neobridge$fromNeoForge(CompoundTag tag) {
         return NeoForgeWorldData.translate(tag);
      }

      @Inject(method = "parse", at = @At("RETURN"))
      private static void neobridge$guardaTag(
         LevelHeightAccessor heightAccessor, RegistryAccess registries, CompoundTag tag,
         CallbackInfoReturnable<SerializableChunkData> cir
      ) {
         SerializableChunkData data = cir.getReturnValue();
         if (data != null) {
            ((DadosDoChunk)(Object)data).neobridge$guarda(tag, null, null);
         }
      }

      @Inject(method = "copyOf", at = @At("RETURN"))
      private static void neobridge$guardaChunk(
         ServerLevel level, ChunkAccess chunk, CallbackInfoReturnable<SerializableChunkData> cir
      ) {
         SerializableChunkData data = cir.getReturnValue();
         if (data != null) {
            ((DadosDoChunk)(Object)data).neobridge$guarda(null, level, chunk);
         }
      }

      @Unique
      private static AuxiliaryLightManager neobridge$auxLight(LevelChunk chunk) {
         return ((IBlockGetterExtension)chunk).getAuxLightManager(chunk.getPos());
      }

      @Inject(method = "read", at = @At("RETURN"))
      private void neobridge$load(
         ServerLevel level, PoiManager poi, RegionStorageInfo info, ChunkPos pos, CallbackInfoReturnable<ProtoChunk> cir
      ) {
         if (cir.getReturnValue() instanceof ImposterProtoChunk full && this.neobridge$tag() != null
            && neobridge$auxLight(full.getWrapped()) instanceof LevelChunkAuxiliaryLightManager lights) {
            lights.deserializeNBT(level.registryAccess(), this.neobridge$tag().getList(LevelChunkAuxiliaryLightManager.LIGHT_NBT_KEY, Tag.TAG_COMPOUND));
         }

         BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
         if (bus.hasListeners(ChunkDataEvent.Load.class)) {
            ProtoChunk chunk = cir.getReturnValue();
            CompoundTag tag = this.neobridge$tag();
            if (chunk != null && tag != null) {
               bus.post(new ChunkDataEvent.Load(chunk, level, tag,
                     chunk instanceof ImposterProtoChunk ? ChunkType.LEVELCHUNK : ChunkType.PROTOCHUNK));
            }
         }
      }

      @Inject(method = "write", at = @At("RETURN"))
      private void neobridge$save(CallbackInfoReturnable<CompoundTag> cir) {
         if (this.neobridge$chunk() instanceof LevelChunk full && neobridge$auxLight(full) instanceof LevelChunkAuxiliaryLightManager lights) {
            ListTag saved = lights.serializeNBT(this.neobridge$level().registryAccess());
            if (saved != null) {
               cir.getReturnValue().put(LevelChunkAuxiliaryLightManager.LIGHT_NBT_KEY, saved);
            }
         }

         BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
         if (bus.hasListeners(ChunkDataEvent.Save.class)) {
            ChunkAccess chunk = this.neobridge$chunk();
            ServerLevel level = this.neobridge$level();
            if (chunk != null && level != null) {
               bus.post(new ChunkDataEvent.Save(chunk, level, cir.getReturnValue()));
            }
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
