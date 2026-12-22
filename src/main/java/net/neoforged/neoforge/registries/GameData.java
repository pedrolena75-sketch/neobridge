package net.neoforged.neoforge.registries;

import net.minecraft.core.IdMapper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class GameData {
   private GameData() {
   }

   public static IdMapper<BlockState> getBlockStateIDMap() {
      return Block.BLOCK_STATE_REGISTRY;
   }
}
