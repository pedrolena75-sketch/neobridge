package net.neoforged.neoforge.server.command;

class TrackCommand {
   private static final java.text.DecimalFormat TIME_FORMAT = null;
   TrackCommand() {
   }
   static com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?> register() {
      return null;
   }

   static class ResetTrackingCommand {
      private ResetTrackingCommand() {
      }
      static com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?> register() {
         return null;
      }
   }

   static class StartTrackingCommand {
      private StartTrackingCommand() {
      }
      static com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?> register() {
         return null;
      }
   }

   static class TrackResults {
      private TrackResults() {
      }
      private static <T> java.util.List<net.neoforged.neoforge.server.timings.ObjectTimings<T>> getSortedTimings(net.neoforged.neoforge.server.timings.TimeTracker<T> p0) {
         return null;
      }
      private static <T> int execute(net.minecraft.commands.CommandSourceStack p0, net.neoforged.neoforge.server.timings.TimeTracker<T> p1, java.util.function.Function<net.neoforged.neoforge.server.timings.ObjectTimings<T>, net.minecraft.network.chat.Component> p2) {
         return 0;
      }
   }

   static class TrackResultsBlockEntity {
      private TrackResultsBlockEntity() {
      }
      static com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?> register() {
         return null;
      }
   }

   static class TrackResultsEntity {
      private TrackResultsEntity() {
      }
      static com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?> register() {
         return null;
      }
   }
}
