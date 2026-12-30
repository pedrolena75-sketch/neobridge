/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.event.network;

import net.minecraft.network.Connection;
import net.minecraft.network.protocol.PacketFlow;
import net.neoforged.bus.api.Event;
import org.jetbrains.annotations.ApiStatus.Internal;

public class ConnectionStartEvent extends Event {
   private final Connection connection;

   @Internal
   public ConnectionStartEvent(Connection connection) {
      this.connection = connection;
   }

   public Connection getConnection() {
      return this.connection;
   }

   public boolean isClient() {
      return this.connection.getSending() == PacketFlow.SERVERBOUND;
   }
}
