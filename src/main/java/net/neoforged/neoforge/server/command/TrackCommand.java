package net.neoforged.neoforge.server.command;

class TrackCommand {
   private static final java.text.DecimalFormat TIME_FORMAT = null;
   TrackCommand() {
   }
   static com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?> register() {
      return (com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?>)dev.neobridge.runtime.LateLink.stub(com.mojang.brigadier.builder.ArgumentBuilder.class, null, TrackCommand.class, "net/neoforged/neoforge/server/command/TrackCommand", "register");
   }

   static class ResetTrackingCommand {
      private ResetTrackingCommand() {
      }
      static com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?> register() {
         return (com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?>)dev.neobridge.runtime.LateLink.stub(com.mojang.brigadier.builder.ArgumentBuilder.class, null, TrackCommand.ResetTrackingCommand.class, "net/neoforged/neoforge/server/command/TrackCommand$ResetTrackingCommand", "register");
      }
   }

   static class StartTrackingCommand {
      private StartTrackingCommand() {
      }
      static com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?> register() {
         return (com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?>)dev.neobridge.runtime.LateLink.stub(com.mojang.brigadier.builder.ArgumentBuilder.class, null, TrackCommand.StartTrackingCommand.class, "net/neoforged/neoforge/server/command/TrackCommand$StartTrackingCommand", "register");
      }
   }

   static class TrackResults {
      private TrackResults() {
      }
      private static <T> java.util.List<net.neoforged.neoforge.server.timings.ObjectTimings<T>> getSortedTimings(net.neoforged.neoforge.server.timings.TimeTracker<T> p0) {
         return (java.util.List<net.neoforged.neoforge.server.timings.ObjectTimings<T>>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, null, TrackCommand.TrackResults.class, "net/neoforged/neoforge/server/command/TrackCommand$TrackResults", "getSortedTimings");
      }
      private static <T> int execute(net.minecraft.commands.CommandSourceStack p0, net.neoforged.neoforge.server.timings.TimeTracker<T> p1, java.util.function.Function<net.neoforged.neoforge.server.timings.ObjectTimings<T>, net.minecraft.network.chat.Component> p2) {
         return 0;
      }
   }

   static class TrackResultsBlockEntity {
      private TrackResultsBlockEntity() {
      }
      static com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?> register() {
         return (com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?>)dev.neobridge.runtime.LateLink.stub(com.mojang.brigadier.builder.ArgumentBuilder.class, null, TrackCommand.TrackResultsBlockEntity.class, "net/neoforged/neoforge/server/command/TrackCommand$TrackResultsBlockEntity", "register");
      }
   }

   static class TrackResultsEntity {
      private TrackResultsEntity() {
      }
      static com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?> register() {
         return (com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?>)dev.neobridge.runtime.LateLink.stub(com.mojang.brigadier.builder.ArgumentBuilder.class, null, TrackCommand.TrackResultsEntity.class, "net/neoforged/neoforge/server/command/TrackCommand$TrackResultsEntity", "register");
      }
   }
}
