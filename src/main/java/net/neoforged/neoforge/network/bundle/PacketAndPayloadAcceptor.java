package net.neoforged.neoforge.network.bundle;

import java.util.function.Consumer;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public final class PacketAndPayloadAcceptor<L extends net.minecraft.network.PacketListener> {
   private final Consumer<Packet<? super L>> consumer;

   public PacketAndPayloadAcceptor(Consumer<Packet<? super L>> consumer) {
      this.consumer = consumer;
   }

   public PacketAndPayloadAcceptor<L> accept(Packet<? super L> packet) {
      this.consumer.accept(packet);
      return this;
   }

   @SuppressWarnings("unchecked")
   public PacketAndPayloadAcceptor<L> accept(CustomPacketPayload payload) {
      return this.accept((Packet<? super L>)(Object)new ClientboundCustomPayloadPacket(payload));
   }

}
