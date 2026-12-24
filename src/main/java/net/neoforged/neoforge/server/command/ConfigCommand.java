package net.neoforged.neoforge.server.command;

public class ConfigCommand {
   public ConfigCommand() {
   }
   public static void onClientCommandsRegister(net.neoforged.neoforge.client.event.RegisterClientCommandsEvent p0) {
   }
   public static void register(com.mojang.brigadier.CommandDispatcher<net.minecraft.commands.CommandSourceStack> p0) {
   }

   public enum ServerModConfigType {
      COMMON, SERVER;
      private ServerModConfigType() {
      }
      public java.lang.String extension() {
         return null;
      }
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
