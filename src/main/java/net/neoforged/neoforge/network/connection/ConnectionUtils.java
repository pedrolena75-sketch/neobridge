package net.neoforged.neoforge.network.connection;

public class ConnectionUtils {
   private static io.netty.util.AttributeKey<net.minecraft.network.Connection> ATTRIBUTE_CONNECTION;
   private ConnectionUtils() {
   }
   public static net.minecraft.network.Connection getConnection(io.netty.channel.ChannelHandlerContext p0) {
      return (net.minecraft.network.Connection)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.Connection.class, null, ConnectionUtils.class, "net/neoforged/neoforge/network/connection/ConnectionUtils", "getConnection");
   }
   public static void setConnection(io.netty.channel.ChannelHandlerContext p0, net.minecraft.network.Connection p1) {
   }
   public static void removeConnection(io.netty.channel.ChannelHandlerContext p0) {
   }
}
