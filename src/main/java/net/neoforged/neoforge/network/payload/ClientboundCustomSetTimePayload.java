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
      return "ClientboundCustomSetTimePayload[gameTime=" + this.gameTime + ", dayTime=" + this.dayTime + ", gameRule=" + this.gameRule + ", dayTimeFraction=" + this.dayTimeFraction + ", dayTimePerTick=" + this.dayTimePerTick + "]";
   }
   public final int hashCode() {
      return java.util.Objects.hash(this.gameTime, this.dayTime, this.gameRule, this.dayTimeFraction, this.dayTimePerTick);
   }
   public final boolean equals(java.lang.Object p0) {
      return p0 instanceof ClientboundCustomSetTimePayload other && java.util.Objects.equals(this.gameTime, other.gameTime) && java.util.Objects.equals(this.dayTime, other.dayTime) && java.util.Objects.equals(this.gameRule, other.gameRule) && java.util.Objects.equals(this.dayTimeFraction, other.dayTimeFraction) && java.util.Objects.equals(this.dayTimePerTick, other.dayTimePerTick);
   }
   public long gameTime() {
      return this.gameTime;
   }
   public long dayTime() {
      return this.dayTime;
   }
   public boolean gameRule() {
      return this.gameRule;
   }
   public float dayTimeFraction() {
      return this.dayTimeFraction;
   }
   public float dayTimePerTick() {
      return this.dayTimePerTick;
   }
}
