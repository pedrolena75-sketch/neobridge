/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.event.entity.player;

import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.Cancelable;
import net.neoforged.bus.api.Event.HasResult;

@HasResult
public class EntityItemPickupEvent extends PlayerEvent implements net.neoforged.bus.api.ICancellableEvent {
   private final ItemEntity item;

   public EntityItemPickupEvent(Player player, ItemEntity item) {
      super(player);
      this.item = item;
   }

   public ItemEntity getItem() {
      return this.item;
   }
}
