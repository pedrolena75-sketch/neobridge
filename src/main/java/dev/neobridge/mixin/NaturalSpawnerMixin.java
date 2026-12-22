package dev.neobridge.mixin;

import dev.neobridge.event.BridgeEventBus;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.random.WeightedRandomList;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.NaturalSpawner;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.MobSpawnSettings;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(NaturalSpawner.class)
public abstract class NaturalSpawnerMixin {
   @Inject(method = "mobsAt", at = @At("RETURN"), cancellable = true)
   private static void neobridge$potentialSpawns(
      ServerLevel level,
      StructureManager structures,
      ChunkGenerator generator,
      MobCategory category,
      BlockPos pos,
      Holder<Biome> biome,
      CallbackInfoReturnable<WeightedRandomList<MobSpawnSettings.SpawnerData>> cir
   ) {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (bus.hasListeners(LevelEvent.PotentialSpawns.class)) {
         LevelEvent.PotentialSpawns event = bus.post(new LevelEvent.PotentialSpawns(level, category, pos, cir.getReturnValue()));
         cir.setReturnValue(event.isCanceled() ? WeightedRandomList.create() : WeightedRandomList.create(event.getSpawnerDataList()));
      }
   }
}
