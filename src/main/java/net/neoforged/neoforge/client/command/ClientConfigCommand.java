package net.neoforged.neoforge.client.command;

public class ClientConfigCommand {
   public ClientConfigCommand() {
   }
   public static void register(com.mojang.brigadier.CommandDispatcher<net.minecraft.commands.CommandSourceStack> p0) {
   }

   public static class ShowFile {
      public ShowFile() {
      }
      static com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?> register() {
         return null;
      }
      private static int showFile(com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> p0) {
         return 0;
      }
   }
}
