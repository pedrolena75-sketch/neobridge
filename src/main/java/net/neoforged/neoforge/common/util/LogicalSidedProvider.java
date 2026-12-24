package net.neoforged.neoforge.common.util;

public class LogicalSidedProvider<T> {
   public static final net.neoforged.neoforge.common.util.LogicalSidedProvider<net.minecraft.util.thread.BlockableEventLoop<? super net.minecraft.server.TickTask>> WORKQUEUE = null;
   public static final net.neoforged.neoforge.common.util.LogicalSidedProvider<java.util.Optional<net.minecraft.world.level.Level>> CLIENTWORLD = null;
   private static java.util.function.Supplier<net.minecraft.client.Minecraft> client;
   private static java.util.function.Supplier<net.minecraft.server.MinecraftServer> server;
   private java.util.function.Function<java.util.function.Supplier<net.minecraft.client.Minecraft>, T> clientSide;
   private java.util.function.Function<java.util.function.Supplier<net.minecraft.server.MinecraftServer>, T> serverSide;
   private LogicalSidedProvider(java.util.function.Function<java.util.function.Supplier<net.minecraft.client.Minecraft>, T> p0, java.util.function.Function<java.util.function.Supplier<net.minecraft.server.MinecraftServer>, T> p1) {
      this.clientSide = p0;
      this.serverSide = p1;
   }
   public static void setClient(java.util.function.Supplier<net.minecraft.client.Minecraft> p0) {
   }
   public static void setServer(java.util.function.Supplier<net.minecraft.server.MinecraftServer> p0) {
   }
   public T get(net.neoforged.fml.LogicalSide p0) {
      return (T)dev.neobridge.runtime.LateLink.stub(Object.class, this, LogicalSidedProvider.class, "net/neoforged/neoforge/common/util/LogicalSidedProvider", "get");
   }
}
