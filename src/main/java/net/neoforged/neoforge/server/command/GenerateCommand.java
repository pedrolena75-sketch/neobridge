package net.neoforged.neoforge.server.command;

class GenerateCommand {
   private static net.neoforged.neoforge.server.command.generation.GenerationTask activeTask;
   private static net.neoforged.neoforge.server.command.generation.GenerationBar generationBar;
   GenerateCommand() {
   }
   static com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?> register() {
      return (com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?>)dev.neobridge.runtime.LateLink.stub(com.mojang.brigadier.builder.ArgumentBuilder.class, null, GenerateCommand.class, "net/neoforged/neoforge/server/command/GenerateCommand", "register");
   }
   private static int getInt(com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> p0, java.lang.String p1) {
      return 0;
   }
   private static boolean getBool(com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> p0, java.lang.String p1) {
      return false;
   }
   private static int executeGeneration(net.minecraft.commands.CommandSourceStack p0, net.minecraft.core.BlockPos p1, int p2, boolean p3) {
      return 0;
   }
   private static int stopGeneration(net.minecraft.commands.CommandSourceStack p0) {
      return 0;
   }
   private static int getGenerationStatus(net.minecraft.commands.CommandSourceStack p0) {
      return 0;
   }
   private static int getGenerationHelp(net.minecraft.commands.CommandSourceStack p0) {
      return 0;
   }
   private static net.neoforged.neoforge.server.command.generation.GenerationTask.Listener createPregenListener(net.minecraft.commands.CommandSourceStack p0) {
      return (net.neoforged.neoforge.server.command.generation.GenerationTask.Listener)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.server.command.generation.GenerationTask.Listener.class, null, GenerateCommand.class, "net/neoforged/neoforge/server/command/GenerateCommand", "createPregenListener");
   }
}
