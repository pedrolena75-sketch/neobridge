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
      return null;
   }
   public final java.lang.String toString() {
      return null;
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
      return null;
   }
   public net.minecraft.network.chat.Component name() {
      return null;
   }
   public byte[] additionalData() {
      return null;
   }
}
