package net.neoforged.neoforge.server.command;

class DataComponentCommand {
   private static final com.mojang.brigadier.exceptions.SimpleCommandExceptionType ERROR_NO_ITEM = null;
   DataComponentCommand() {
   }
   public static com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?> register() {
      return (com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?>)dev.neobridge.runtime.LateLink.stub(com.mojang.brigadier.builder.ArgumentBuilder.class, null, DataComponentCommand.class, "net/neoforged/neoforge/server/command/DataComponentCommand", "register");
   }
   private static int listComponents(com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> p0) {
      return 0;
   }
   private static java.lang.String getTypeId(net.minecraft.core.component.DataComponentType<?> p0) {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, null, DataComponentCommand.class, "net/neoforged/neoforge/server/command/DataComponentCommand", "getTypeId");
   }
   private static net.minecraft.network.chat.Component print(net.minecraft.core.component.DataComponentType<?> p0, java.lang.Object p1, net.minecraft.ChatFormatting p2, net.minecraft.network.chat.Component p3) {
      return (net.minecraft.network.chat.Component)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.chat.Component.class, null, DataComponentCommand.class, "net/neoforged/neoforge/server/command/DataComponentCommand", "print");
   }
}
