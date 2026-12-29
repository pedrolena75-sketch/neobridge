/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.event;

import dev.neobridge.NeoBridge;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

public class ServerChatEvent extends Event implements ICancellableEvent {
   private final ServerPlayer player;
   private final String rawText;
   private Component message;

   public ServerChatEvent(ServerPlayer player, String rawText, Component message) {
      this.player = player;
      this.rawText = rawText;
      this.message = message;
   }

   public ServerPlayer getPlayer() {
      return this.player;
   }

   public String getUsername() {
      return this.player.getGameProfile().getName();
   }

   public String getRawText() {
      return this.rawText;
   }

   public void setMessage(Component message) {
      NeoBridge.LOG.warn("ServerChatEvent.setMessage nao e suportado pelo NeoBridge; a mensagem original sera enviada");
      this.message = message;
   }

   public Component getMessage() {
      return this.message;
   }
}
