package net.neoforged.neoforge.network.payload;

public final class ClientboundCustomSetTimePayload implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
   private long gameTime;
   private long dayTime;
   private boolean gameRule;
   private float dayTimeFraction;
   private float dayTimePerTick;
   public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.ClientboundCustomSetTimePayload> TYPE = null;
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, net.neoforged.neoforge.network.payload.ClientboundCustomSetTimePayload> STREAM_CODEC = null;
   public ClientboundCustomSetTimePayload(long p0, long p1, boolean p2, float p3, float p4) {
      this.gameTime = p0;
      this.dayTime = p1;
      this.gameRule = p2;
      this.dayTimeFraction = p3;
      this.dayTimePerTick = p4;
   }
   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.ClientboundCustomSetTimePayload> type() {
      return (net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.ClientboundCustomSetTimePayload>)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type.class, this, ClientboundCustomSetTimePayload.class, "net/neoforged/neoforge/network/payload/ClientboundCustomSetTimePayload", "type");
   }
   public final java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, ClientboundCustomSetTimePayload.class, "net/neoforged/neoforge/network/payload/ClientboundCustomSetTimePayload", "toString");
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public long gameTime() {
      return 0L;
   }
   public long dayTime() {
      return 0L;
   }
   public boolean gameRule() {
      return false;
   }
   public float dayTimeFraction() {
      return 0.0F;
   }
   public float dayTimePerTick() {
      return 0.0F;
   }
}
