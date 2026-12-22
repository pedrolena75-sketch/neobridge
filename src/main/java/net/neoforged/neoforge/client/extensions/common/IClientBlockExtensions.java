package net.neoforged.neoforge.client.extensions.common;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.HitResult;

public interface IClientBlockExtensions {
   IClientBlockExtensions DEFAULT = new IClientBlockExtensions() {
   };
   Map<Block, IClientBlockExtensions> NEOBRIDGE$BY_BLOCK = new ConcurrentHashMap<>();

   static IClientBlockExtensions of(BlockState state) {
      return of(state.getBlock());
   }

   static IClientBlockExtensions of(Block block) {
      return NEOBRIDGE$BY_BLOCK.getOrDefault(block, DEFAULT);
   }

   default boolean addHitEffects(BlockState state, Level level, HitResult target, ParticleEngine manager) {
      return false;
   }

   default boolean addDestroyEffects(BlockState state, Level level, BlockPos pos, ParticleEngine manager) {
      return !state.shouldSpawnTerrainParticles();
   }
}
