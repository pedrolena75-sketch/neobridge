package net.neoforged.neoforge.network.filters;

public abstract class VanillaPacketFilter extends io.netty.handler.codec.MessageToMessageEncoder<net.minecraft.network.protocol.Packet<?>> implements net.neoforged.neoforge.network.filters.DynamicChannelHandler {
   protected java.util.Map<java.lang.Class<? extends net.minecraft.network.protocol.Packet<?>>, java.util.function.BiConsumer<net.minecraft.network.protocol.Packet<?>, java.util.List<? super net.minecraft.network.protocol.Packet<?>>>> handlers;
   protected VanillaPacketFilter(java.util.Map<java.lang.Class<? extends net.minecraft.network.protocol.Packet<?>>, java.util.function.BiConsumer<net.minecraft.network.protocol.Packet<?>, java.util.List<? super net.minecraft.network.protocol.Packet<?>>>> p0) {
      this.handlers = p0;
   }
   protected static <T extends net.minecraft.network.protocol.Packet<?>> java.util.Map.Entry<java.lang.Class<? extends net.minecraft.network.protocol.Packet<?>>, java.util.function.BiConsumer<net.minecraft.network.protocol.Packet<?>, java.util.List<? super net.minecraft.network.protocol.Packet<?>>>> handler(java.lang.Class<T> p0, java.util.function.Function<T, ? extends net.minecraft.network.protocol.Packet<?>> p1) {
      return (java.util.Map.Entry<java.lang.Class<? extends net.minecraft.network.protocol.Packet<?>>, java.util.function.BiConsumer<net.minecraft.network.protocol.Packet<?>, java.util.List<? super net.minecraft.network.protocol.Packet<?>>>>)dev.neobridge.runtime.LateLink.stub(java.util.Map.Entry.class, null, VanillaPacketFilter.class, "net/neoforged/neoforge/network/filters/VanillaPacketFilter", "handler");
   }
   protected static <T extends net.minecraft.network.protocol.Packet<?>> java.util.Map.Entry<java.lang.Class<? extends net.minecraft.network.protocol.Packet<?>>, java.util.function.BiConsumer<net.minecraft.network.protocol.Packet<?>, java.util.List<? super net.minecraft.network.protocol.Packet<?>>>> handler(java.lang.Class<T> p0, java.util.function.BiConsumer<net.minecraft.network.protocol.Packet<?>, java.util.List<? super net.minecraft.network.protocol.Packet<?>>> p1) {
      return (java.util.Map.Entry<java.lang.Class<? extends net.minecraft.network.protocol.Packet<?>>, java.util.function.BiConsumer<net.minecraft.network.protocol.Packet<?>, java.util.List<? super net.minecraft.network.protocol.Packet<?>>>>)dev.neobridge.runtime.LateLink.stub(java.util.Map.Entry.class, null, VanillaPacketFilter.class, "net/neoforged/neoforge/network/filters/VanillaPacketFilter", "handler");
   }
   public abstract boolean isNecessary(net.minecraft.network.Connection p0);
   protected void encode(io.netty.channel.ChannelHandlerContext p0, net.minecraft.network.protocol.Packet<?> p1, java.util.List<java.lang.Object> p2) {
   }
}
