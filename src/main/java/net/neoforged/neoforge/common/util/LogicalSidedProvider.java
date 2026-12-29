package net.neoforged.neoforge.common.util;

import java.util.Optional;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.util.thread.BlockableEventLoop;
import net.minecraft.world.level.Level;
import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

/** A mesma pergunta com uma resposta por lado: a fila de tarefas, ou o mundo que o cliente esta a ver. */
public class LogicalSidedProvider<T> {
   public static final LogicalSidedProvider<BlockableEventLoop<? super TickTask>> WORKQUEUE = new LogicalSidedProvider<>(Supplier::get, Supplier::get);
   public static final LogicalSidedProvider<Optional<Level>> CLIENTWORLD = new LogicalSidedProvider<>(
      client -> Optional.ofNullable(client.get().level), server -> Optional.empty()
   );
   private static Supplier<Minecraft> client; // posto pelo NeoBridgeClient: no servidor o Minecraft nao existe
   private static Supplier<MinecraftServer> server = ServerLifecycleHooks::getCurrentServer;
   private final Function<Supplier<Minecraft>, T> clientSide;
   private final Function<Supplier<MinecraftServer>, T> serverSide;

   private LogicalSidedProvider(Function<Supplier<Minecraft>, T> clientSide, Function<Supplier<MinecraftServer>, T> serverSide) {
      this.clientSide = clientSide;
      this.serverSide = serverSide;
   }

   public static void setClient(Supplier<Minecraft> client) {
      LogicalSidedProvider.client = client;
   }

   public static void setServer(Supplier<MinecraftServer> server) {
      LogicalSidedProvider.server = server;
   }

   public T get(LogicalSide side) {
      return side == LogicalSide.CLIENT ? this.clientSide.apply(client) : this.serverSide.apply(server);
   }
}
