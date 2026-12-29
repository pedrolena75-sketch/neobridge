package dev.neobridge.ext;

import io.netty.channel.Channel;
import net.minecraft.network.ProtocolInfo;
import net.minecraft.network.protocol.PacketFlow;

/** O que o NeoForge deixa perguntar a uma ligacao do jogo. */
public interface ConnectionAccess {
   Channel channel();

   PacketFlow getDirection();

   ProtocolInfo<?> getInboundProtocol();
}
