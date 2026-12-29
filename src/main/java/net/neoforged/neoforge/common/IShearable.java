/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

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
      if (this instanceof Entity entity && level instanceof net.minecraft.server.level.ServerLevel server) {
         ItemEntity item = entity.spawnAtLocation(server, drop, 1.0F);
         if (item != null) {
            item.setDeltaMovement(
               item.getDeltaMovement()
                  .add(
                     (entity.getRandom().nextFloat() - entity.getRandom().nextFloat()) * 0.1F,
                     entity.getRandom().nextFloat() * 0.05F,
                     (entity.getRandom().nextFloat() - entity.getRandom().nextFloat()) * 0.1F
                  )
            );
         }
      } else {
         net.minecraft.world.level.block.Block.popResource(level, pos, drop);
      }
   }
}
