package net.neoforged.neoforge.client;

public class ClientCommandHandler {
   private static final org.apache.logging.log4j.Logger LOGGER = null;
   private static com.mojang.brigadier.CommandDispatcher<net.minecraft.commands.CommandSourceStack> commands;
   public ClientCommandHandler() {
   }
   public static void init() {
   }
   private static void handleClientPlayerLogin(net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent.LoggingIn p0) {
   }
   public static com.mojang.brigadier.CommandDispatcher<net.minecraft.commands.SharedSuggestionProvider> mergeServerCommands(com.mojang.brigadier.CommandDispatcher<net.minecraft.commands.SharedSuggestionProvider> p0, net.minecraft.commands.CommandBuildContext p1) {
      return (com.mojang.brigadier.CommandDispatcher<net.minecraft.commands.SharedSuggestionProvider>)dev.neobridge.runtime.LateLink.stub(com.mojang.brigadier.CommandDispatcher.class, null, ClientCommandHandler.class, "net/neoforged/neoforge/client/ClientCommandHandler", "mergeServerCommands");
   }
   public static com.mojang.brigadier.CommandDispatcher<net.minecraft.commands.CommandSourceStack> getDispatcher() {
      return (com.mojang.brigadier.CommandDispatcher<net.minecraft.commands.CommandSourceStack>)dev.neobridge.runtime.LateLink.stub(com.mojang.brigadier.CommandDispatcher.class, null, ClientCommandHandler.class, "net/neoforged/neoforge/client/ClientCommandHandler", "getDispatcher");
   }
   public static net.neoforged.neoforge.client.ClientCommandSourceStack getSource() {
      return (net.neoforged.neoforge.client.ClientCommandSourceStack)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.client.ClientCommandSourceStack.class, null, ClientCommandHandler.class, "net/neoforged/neoforge/client/ClientCommandHandler", "getSource");
   }
   private static <S> void copy(com.mojang.brigadier.tree.CommandNode<S> p0, com.mojang.brigadier.tree.CommandNode<S> p1) {
   }
   public static boolean runCommand(java.lang.String p0) {
      return false;
   }
}
