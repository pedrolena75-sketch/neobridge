package net.neoforged.neoforge.server.command;

class EntityCommand {
   EntityCommand() {
   }
   static com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?> register() {
      return (com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?>)dev.neobridge.runtime.LateLink.stub(com.mojang.brigadier.builder.ArgumentBuilder.class, null, EntityCommand.class, "net/neoforged/neoforge/server/command/EntityCommand", "register");
   }

   static class EntityListCommand {
      private static final com.mojang.brigadier.exceptions.SimpleCommandExceptionType INVALID_FILTER = null;
      private static final com.mojang.brigadier.exceptions.DynamicCommandExceptionType INVALID_DIMENSION = null;
      private static final com.mojang.brigadier.exceptions.SimpleCommandExceptionType NO_ENTITIES = null;
      private EntityListCommand() {
      }
      static com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?> register() {
         return (com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?>)dev.neobridge.runtime.LateLink.stub(com.mojang.brigadier.builder.ArgumentBuilder.class, null, EntityCommand.EntityListCommand.class, "net/neoforged/neoforge/server/command/EntityCommand$EntityListCommand", "register");
      }
      private static int execute(net.minecraft.commands.CommandSourceStack p0, java.lang.String p1, net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> p2) {
         return 0;
      }
   }
}
