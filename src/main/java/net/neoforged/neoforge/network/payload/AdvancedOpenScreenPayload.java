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
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, AdvancedOpenScreenPayload.class, "net/neoforged/neoforge/network/payload/AdvancedOpenScreenPayload", "toString");
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public int windowId() {
      return 0;
   }
   public net.minecraft.world.inventory.MenuType<?> menuType() {
      return (net.minecraft.world.inventory.MenuType<?>)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.inventory.MenuType.class, this, AdvancedOpenScreenPayload.class, "net/neoforged/neoforge/network/payload/AdvancedOpenScreenPayload", "menuType");
   }
   public net.minecraft.network.chat.Component name() {
      return (net.minecraft.network.chat.Component)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.chat.Component.class, this, AdvancedOpenScreenPayload.class, "net/neoforged/neoforge/network/payload/AdvancedOpenScreenPayload", "name");
   }
   public byte[] additionalData() {
      return (byte[])dev.neobridge.runtime.LateLink.stub(byte[].class, this, AdvancedOpenScreenPayload.class, "net/neoforged/neoforge/network/payload/AdvancedOpenScreenPayload", "additionalData");
   }
}
