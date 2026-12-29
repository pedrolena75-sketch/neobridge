/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.network.handling;

import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/**
 * Um handler para cada sentido do mesmo pacote (o ARLib regista assim os seus). Antes ficava uma classe vazia, que nao
 * implementava IPayloadHandler: o primeiro pacote do ARLib ao entrar no mundo parava o jogo com IncompatibleClassChangeError.
 */
public record DirectionalPayloadHandler<T extends CustomPacketPayload>(IPayloadHandler<T> clientSide, IPayloadHandler<T> serverSide)
   implements IPayloadHandler<T> {
   @Override
   public void handle(T payload, IPayloadContext context) {
      if (context.flow() == PacketFlow.CLIENTBOUND) {
         this.clientSide.handle(payload, context);
      } else if (context.flow() == PacketFlow.SERVERBOUND) {
         this.serverSide.handle(payload, context);
      }
   }
}
