package net.neoforged.neoforge.network.payload;

public final class AdvancedOpenScreenPayload implements net.minecraft.network.protocol.common.custom.CustomPacketPayload {
   private int windowId;
   private net.minecraft.world.inventory.MenuType<?> menuType;
   private net.minecraft.network.chat.Component name;
   private byte[] additionalData;
   public static final net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.AdvancedOpenScreenPayload> TYPE = null;
   public static final net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, net.neoforged.neoforge.network.payload.AdvancedOpenScreenPayload> STREAM_CODEC = null;
   public AdvancedOpenScreenPayload(int p0, net.minecraft.world.inventory.MenuType<?> p1, net.minecraft.network.chat.Component p2, byte[] p3) {
      this.windowId = p0;
      this.menuType = p1;
      this.name = p2;
      this.additionalData = p3;
   }
   public net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.AdvancedOpenScreenPayload> type() {
      return (net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<net.neoforged.neoforge.network.payload.AdvancedOpenScreenPayload>)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type.class, this, AdvancedOpenScreenPayload.class, "net/neoforged/neoforge/network/payload/AdvancedOpenScreenPayload", "type");
   }
   public final java.lang.String toString() {
      return "AdvancedOpenScreenPayload[windowId=" + this.windowId + ", menuType=" + this.menuType + ", name=" + this.name + ", additionalData=" + this.additionalData + "]";
   }
   public final int hashCode() {
      return java.util.Objects.hash(this.windowId, this.menuType, this.name, this.additionalData);
   }
   public final boolean equals(java.lang.Object p0) {
      return p0 instanceof AdvancedOpenScreenPayload other && java.util.Objects.equals(this.windowId, other.windowId) && java.util.Objects.equals(this.menuType, other.menuType) && java.util.Objects.equals(this.name, other.name) && java.util.Objects.equals(this.additionalData, other.additionalData);
   }
   public int windowId() {
      return this.windowId;
   }
   public net.minecraft.world.inventory.MenuType<?> menuType() {
      return this.menuType;
   }
   public net.minecraft.network.chat.Component name() {
      return this.name;
   }
   public byte[] additionalData() {
      return this.additionalData;
   }
}
