package net.neoforged.neoforge.network.payload;

public final class ExtensibleEnumAcknowledgePayload implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
   public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.ExtensibleEnumAcknowledgePayload> TYPE = null;
   public static final net.neoforged.neoforge.network.payload.ExtensibleEnumAcknowledgePayload INSTANCE = null;
   public static final net.minecraft.network.codec.StreamCodec<io.netty.buffer.ByteBuf, net.neoforged.neoforge.network.payload.ExtensibleEnumAcknowledgePayload> STREAM_CODEC = null;
   private ExtensibleEnumAcknowledgePayload() {
   }
   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.ExtensibleEnumAcknowledgePayload> type() {
      return (net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.ExtensibleEnumAcknowledgePayload>)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type.class, this, ExtensibleEnumAcknowledgePayload.class, "net/neoforged/neoforge/network/payload/ExtensibleEnumAcknowledgePayload", "type");
   }
}
