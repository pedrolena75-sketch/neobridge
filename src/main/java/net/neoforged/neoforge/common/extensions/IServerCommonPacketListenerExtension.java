package net.neoforged.neoforge.common.extensions;

public interface IServerCommonPacketListenerExtension extends net.neoforged.neoforge.common.extensions.ICommonPacketListener {
   public default void send(net.minecraft.network.protocol.common.custom.CustomPacketPayload p0) {
   }
   public abstract void send(net.minecraft.network.protocol.Packet<?> p0, net.minecraft.network.PacketSendListener p1);
   public default void send(net.minecraft.network.protocol.common.custom.CustomPacketPayload p0, net.minecraft.network.PacketSendListener p1) {
   }
}
