/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.event.entity.player;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

/** So existe no Forge: um mod pode recusar a cama antes de o jogo decidir. */
public class PlayerSleepInBedEvent extends PlayerEvent {
   private final Optional<BlockPos> pos;
   @Nullable
   private Player.BedSleepingProblem result;

   public PlayerSleepInBedEvent(Player player, Optional<BlockPos> pos) {
      super(player);
      this.pos = pos;
   }

   @Nullable
   public Player.BedSleepingProblem getResultStatus() {
      return this.result;
   }

   public void setResult(Player.BedSleepingProblem result) {
      this.result = result;
   }

   @Nullable
   public BlockPos getPos() {
      return this.pos.orElse(null);
   }

   public Optional<BlockPos> getOptionalPos() {
      return this.pos;
   }
}
