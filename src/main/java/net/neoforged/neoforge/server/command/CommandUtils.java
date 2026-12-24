package net.neoforged.neoforge.server.command;

public final class CommandUtils {
   private CommandUtils() {
   }
   public static java.util.concurrent.CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestRegistries(com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> p0, com.mojang.brigadier.suggestion.SuggestionsBuilder p1) {
      return null;
   }
   public static <T extends net.minecraft.core.Registry<?>> com.mojang.brigadier.suggestion.SuggestionProvider<net.minecraft.commands.CommandSourceStack> suggestFromRegistry(java.util.function.Function<net.minecraft.core.Registry<?>, java.lang.Iterable<net.minecraft.resources.ResourceLocation>> p0, java.lang.String p1, net.minecraft.resources.ResourceKey<net.minecraft.core.Registry<T>> p2) {
      return null;
   }
   public static <T> java.util.Optional<net.minecraft.resources.ResourceKey<T>> getResourceKey(com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> p0, java.lang.String p1, net.minecraft.resources.ResourceKey<net.minecraft.core.Registry<T>> p2) {
      return null;
   }
}
