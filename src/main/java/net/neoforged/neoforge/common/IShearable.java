package net.neoforged.neoforge.common;

import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public interface IShearable {
   default boolean isShearable(Player player, ItemStack item, Level level, BlockPos pos) {
      return true;
   }

   default List<ItemStack> onSheared(Player player, ItemStack item, Level level, BlockPos pos) {
      return List.of();
   }

   default void spawnShearedDrop(Level level, BlockPos pos, ItemStack drop) {
   }
}
