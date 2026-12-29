/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.animal.MushroomCow;
import net.minecraft.world.entity.animal.SnowGolem;
import net.minecraft.world.entity.monster.Bogged;
import net.minecraft.world.phys.Vec3;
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

    /**
     * Performs the logic used to drop a shear result into the world at the correct position and with the proper movement.
     * <br>
     * {@linkplain Entity Entities} may respect their internal position values instead of relying on the {@code pos} parameter.
     *
     * @param level The current level.
     * @param pos   The block position of this object (if this is an entity, the value of {@link Entity#blockPosition()}.
     * @param drop  The stack to drop, from the list of drops returned by {@link #onSheared}.
     */
    default void spawnShearedDrop(ServerLevel level, BlockPos pos, ItemStack drop) {
        if (this instanceof SnowGolem golem) {
            // SnowGolem#shear uses spawnAtLocation(..., this.getEyeHeight());
            golem.spawnAtLocation(level, drop, golem.getEyeHeight());
        } else if (this instanceof Bogged bogged) {
            // Bogged#spawnShearedMushrooms uses spawnAtLocation(..., this.getBbHeight());
            bogged.spawnAtLocation(level, drop, bogged.getBbHeight());
        } else if (this instanceof MushroomCow cow) {
            // We patch Mooshrooms from using addFreshEntity to spawnAtLocation to spawnAtLocation to capture the drops.
            // In case a mod is also capturing drops, we also replicate that logic here.
            ItemEntity itemEntity = cow.spawnAtLocation(level, drop, cow.getBbHeight());
            if (itemEntity != null) {
                itemEntity.setNoPickUpDelay();
            }
        } else if (this instanceof Entity entity) {
            // Everything else uses the "default" rules invented by Sheep#shear, which uses a y-offset of 1 and these random delta movement values.
            ItemEntity itemEntity = entity.spawnAtLocation(level, drop, 1);
            if (itemEntity != null) {
                RandomSource rand = entity.getRandom();
                Vec3 newDelta = itemEntity.getDeltaMovement().add(
                        (rand.nextFloat() - rand.nextFloat()) * 0.1F,
                        rand.nextFloat() * 0.05F,
                        (rand.nextFloat() - rand.nextFloat()) * 0.1F);
                itemEntity.setDeltaMovement(newDelta);
            }
        } else {
            // If we aren't an entity, fallback to spawning the item at the given position.
            level.addFreshEntity(new ItemEntity(level, pos.getX(), pos.getY(), pos.getZ(), drop));
        }
    }
}
