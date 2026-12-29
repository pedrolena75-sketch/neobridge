/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.network.simple;

import java.util.function.Consumer;
import net.minecraft.network.protocol.PacketFlow;

/** Em que sentido andam as mensagens que se registam a seguir; null e nos dois. */
public interface BaseProtocol<FLOW, PROTOCOL extends BaseProtocol<FLOW, PROTOCOL>> {
   FLOW flow(PacketFlow flow);

   @SuppressWarnings("unchecked")
   default PROTOCOL flow(PacketFlow flow, Consumer<FLOW> consumer) {
      consumer.accept(this.flow(flow));
      return (PROTOCOL)this;
   }

   default FLOW clientbound() {
      return this.flow(PacketFlow.CLIENTBOUND);
   }

   default PROTOCOL clientbound(Consumer<FLOW> consumer) {
      return this.flow(PacketFlow.CLIENTBOUND, consumer);
   }

   default FLOW serverbound() {
      return this.flow(PacketFlow.SERVERBOUND);
   }

   default PROTOCOL serverbound(Consumer<FLOW> consumer) {
      return this.flow(PacketFlow.SERVERBOUND, consumer);
   }

   default FLOW bidirectional() {
      return this.flow((PacketFlow)null);
   }

   default PROTOCOL bidirectional(Consumer<FLOW> consumer) {
      return this.flow(null, consumer);
   }

   default PROTOCOL flow(Consumer<FLOW> consumer) {
      return this.flow(null, consumer);
   }
}
