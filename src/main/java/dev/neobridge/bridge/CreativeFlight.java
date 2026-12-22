package dev.neobridge.bridge;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.common.NeoForgeMod;

/** Atributo neoforge:creative_flight: quando maior que zero o jogador pode voar como no criativo. */
public final class CreativeFlight {
   private static final Set<UUID> GRANTED = new HashSet<>();

   private CreativeFlight() {
   }

   public static void tick(MinecraftServer server) {
      for (ServerPlayer player : server.getPlayerList().getPlayers()) {
         if (player.isCreative() || player.isSpectator()) {
            continue;
         }

         boolean allowed = player.getAttributeValue(NeoForgeMod.CREATIVE_FLIGHT) > 0.0;
         if (allowed && !player.getAbilities().mayfly) {
            player.getAbilities().mayfly = true;
            GRANTED.add(player.getUUID());
            player.onUpdateAbilities();
         } else if (!allowed && GRANTED.remove(player.getUUID())) {
            player.getAbilities().mayfly = false;
            player.getAbilities().flying = false;
            player.onUpdateAbilities();
         }
      }
   }
}
