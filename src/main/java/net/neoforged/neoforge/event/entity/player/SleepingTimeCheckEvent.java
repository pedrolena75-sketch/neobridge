package net.neoforged.neoforge.event.entity.player;

import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;

/** Do Forge: sao horas de dormir? O setResult responde (ALLOW, DENY, ou DEFAULT para o jogo decidir). */
public class SleepingTimeCheckEvent extends PlayerEvent {
   private final Optional<BlockPos> sleepingLocation;

   public SleepingTimeCheckEvent(Player player, Optional<BlockPos> sleepingLocation) {
      super(player);
      this.sleepingLocation = sleepingLocation;
   }

   public Optional<BlockPos> getSleepingLocation() {
      return this.sleepingLocation;
   }
}
