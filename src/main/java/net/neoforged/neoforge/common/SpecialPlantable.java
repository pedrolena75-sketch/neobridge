package net.neoforged.neoforge.common;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;

public interface SpecialPlantable {
   boolean canPlacePlantAtPosition(ItemStack itemStack, LevelReader level, BlockPos pos, Direction direction);

   void spawnPlantAtPosition(ItemStack itemStack, LevelAccessor level, BlockPos pos, Direction direction);

   default boolean villagerCanPlantItem(net.minecraft.world.entity.npc.Villager villager) {
      return false;
   }
}
