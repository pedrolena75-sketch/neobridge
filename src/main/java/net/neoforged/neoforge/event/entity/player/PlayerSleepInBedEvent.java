package net.neoforged.neoforge.event.entity.player;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

/** Do Forge: um jogador vai deitar-se, e o mod pode dizer porque nao. */
public class PlayerSleepInBedEvent extends PlayerEvent {
   private final Optional<BlockPos> pos;
   private Player.BedSleepingProblem result;

   public PlayerSleepInBedEvent(Player player, Optional<BlockPos> pos) {
      super(player);
      this.pos = pos;
   }

   public Player.BedSleepingProblem getResultStatus() {
      return this.result;
   }

   public void setResult(Player.BedSleepingProblem result) {
      this.result = result;
   }

   public BlockPos getPos() {
      return this.pos.orElse(null);
   }

   public Optional<BlockPos> getOptionalPos() {
      return this.pos;
   }
}
