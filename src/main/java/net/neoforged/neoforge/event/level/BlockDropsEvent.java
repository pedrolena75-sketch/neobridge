/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.event.level;

import net.minecraft.world.level.block.Block;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.ICancellableEvent;

public class BlockDropsEvent extends BlockEvent implements ICancellableEvent {
   private final BlockEntity blockEntity;
   private final List<ItemEntity> drops;
   private final Entity breaker;
   private final ItemStack tool;
   private int experience;

   public BlockDropsEvent(ServerLevel level, BlockPos pos, BlockState state, BlockEntity blockEntity, List<ItemEntity> drops, Entity breaker, ItemStack tool) {
      super(level, pos, state);
      this.blockEntity = blockEntity;
      this.drops = drops;
      this.breaker = breaker;
      this.tool = tool;
   }

   public List<ItemEntity> getDrops() {
      return this.drops;
   }

   public BlockEntity getBlockEntity() {
      return this.blockEntity;
   }

   public Entity getBreaker() {
      return this.breaker;
   }

   public ItemStack getTool() {
      return this.tool;
   }

   public int getDroppedExperience() {
      return this.experience;
   }

   public void setDroppedExperience(int experience) {
      this.experience = Math.max(0, experience);
   }

   @Override
   public ServerLevel getLevel() {
      return (ServerLevel)super.getLevel();
   }

    /**
     * Cancels this event, preventing any drops from being spawned and preventing {@link Block#spawnAfterBreak} from being called.
     * <p>
     * Also prevents experience from being spawned.
     */
    @Override
    public void setCanceled(boolean canceled) {
        ICancellableEvent.super.setCanceled(canceled);
    }
}
