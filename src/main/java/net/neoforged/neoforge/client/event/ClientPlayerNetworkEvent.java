package net.neoforged.neoforge.client.event;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.Connection;
import net.neoforged.bus.api.Event;

public abstract class ClientPlayerNetworkEvent extends Event {
   private final MultiPlayerGameMode gameMode;
   private final LocalPlayer player;
   private final Connection connection;

   protected ClientPlayerNetworkEvent(MultiPlayerGameMode gameMode, LocalPlayer player, Connection connection) {
      this.gameMode = gameMode;
      this.player = player;
      this.connection = connection;
   }

   public MultiPlayerGameMode getMultiPlayerGameMode() {
      return this.gameMode;
   }

   public LocalPlayer getPlayer() {
      return this.player;
   }

   public Connection getConnection() {
      return this.connection;
   }

   public static class LoggingIn extends ClientPlayerNetworkEvent {
      public LoggingIn(MultiPlayerGameMode gameMode, LocalPlayer player, Connection connection) {
         super(gameMode, player, connection);
      }
   }

   /** O jogador do cliente foi recriado (renascer, mudar de dimensao). */
   public static class Clone extends ClientPlayerNetworkEvent {
      private final LocalPlayer oldPlayer;

      public Clone(MultiPlayerGameMode gameMode, LocalPlayer oldPlayer, LocalPlayer newPlayer, Connection connection) {
         super(gameMode, newPlayer, connection);
         this.oldPlayer = oldPlayer;
      }

      public LocalPlayer getOldPlayer() {
         return this.oldPlayer;
      }

      public LocalPlayer getNewPlayer() {
         return this.getPlayer();
      }
   }

   public static class LoggingOut extends ClientPlayerNetworkEvent {
      public LoggingOut(MultiPlayerGameMode gameMode, LocalPlayer player, Connection connection) {
         super(gameMode, player, connection);
      }
   }
}
