/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.event.entity.player;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.event.entity.living.LivingEvent;
import net.neoforged.bus.api.Event.HasResult;

@HasResult
public class SleepingLocationCheckEvent extends LivingEvent {
   private final BlockPos sleepingLocation;

   public SleepingLocationCheckEvent(LivingEntity player, BlockPos sleepingLocation) {
      super(player);
      this.sleepingLocation = sleepingLocation;
   }

   public BlockPos getSleepingLocation() {
      return this.sleepingLocation;
   }
}
