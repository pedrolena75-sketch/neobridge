package net.neoforged.neoforge.server.command;

class DimensionsCommand {
   DimensionsCommand() {
   }
   static com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?> register() {
      return (com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?>)dev.neobridge.runtime.LateLink.stub(com.mojang.brigadier.builder.ArgumentBuilder.class, null, DimensionsCommand.class, "net/neoforged/neoforge/server/command/DimensionsCommand", "register");
   }
}
