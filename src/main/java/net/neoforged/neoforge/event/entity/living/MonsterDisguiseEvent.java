/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.event.entity.living;

import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.neoforged.bus.api.Cancelable;

public class MonsterDisguiseEvent extends LivingEvent implements net.neoforged.bus.api.ICancellableEvent {
   private final Player player;

   public MonsterDisguiseEvent(Monster monster, Player player) {
      super(monster);
      this.player = player;
   }

   public Player getPlayer() {
      return this.player;
   }

   public Monster getEntity() {
      return (Monster)super.getEntity();
   }
}
