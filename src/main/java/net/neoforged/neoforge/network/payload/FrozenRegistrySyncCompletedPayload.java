package net.neoforged.neoforge.network.payload;

public final class FrozenRegistrySyncCompletedPayload implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
   public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.FrozenRegistrySyncCompletedPayload> TYPE = null;
   public static final net.neoforged.neoforge.network.payload.FrozenRegistrySyncCompletedPayload INSTANCE = null;
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, net.neoforged.neoforge.network.payload.FrozenRegistrySyncCompletedPayload> STREAM_CODEC = null;
   private FrozenRegistrySyncCompletedPayload() {
   }
   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.FrozenRegistrySyncCompletedPayload> type() {
      return (net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.FrozenRegistrySyncCompletedPayload>)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type.class, this, FrozenRegistrySyncCompletedPayload.class, "net/neoforged/neoforge/network/payload/FrozenRegistrySyncCompletedPayload", "type");
   }
}
