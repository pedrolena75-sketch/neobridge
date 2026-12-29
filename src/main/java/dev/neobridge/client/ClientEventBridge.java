package dev.neobridge.client;

import dev.neobridge.event.BridgeEventBus;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents.Unload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Join;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;

final class ClientEventBridge {
   private ClientEventBridge() {
   }

   static void install() {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      ClientPlayConnectionEvents.JOIN
         .register((Join)(handler, sender, client) -> bus.post(new ClientPlayerNetworkEvent.LoggingIn(client.gameMode, client.player, handler.getConnection())));
      ClientPlayConnectionEvents.DISCONNECT
         .register((Disconnect)(handler, client) -> {
            bus.post(new ClientPlayerNetworkEvent.LoggingOut(client.gameMode, client.player, handler.getConnection()));
            dev.neobridge.NeoModManager.worldClosed();
         });
      ClientEntityEvents.ENTITY_UNLOAD.register((Unload)(entity, level) -> {
         if (bus.hasListeners(EntityLeaveLevelEvent.class)) {
            bus.post(new EntityLeaveLevelEvent(entity, level));
         }
      });
   }
}
