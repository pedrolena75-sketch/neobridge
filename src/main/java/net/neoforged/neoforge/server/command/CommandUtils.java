package net.neoforged.neoforge.server.command;

public final class CommandUtils {
   private CommandUtils() {
   }
   public static java.util.concurrent.CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> suggestRegistries(com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> p0, com.mojang.brigadier.suggestion.SuggestionsBuilder p1) {
      return (java.util.concurrent.CompletableFuture<com.mojang.brigadier.suggestion.Suggestions>)dev.neobridge.runtime.LateLink.stub(java.util.concurrent.CompletableFuture.class, null, CommandUtils.class, "net/neoforged/neoforge/server/command/CommandUtils", "suggestRegistries");
   }
   public static <T extends net.minecraft.core.Registry<?>> com.mojang.brigadier.suggestion.SuggestionProvider<net.minecraft.commands.CommandSourceStack> suggestFromRegistry(java.util.function.Function<net.minecraft.core.Registry<?>, java.lang.Iterable<net.minecraft.resources.ResourceLocation>> p0, java.lang.String p1, net.minecraft.resources.ResourceKey<net.minecraft.core.Registry<T>> p2) {
      return (com.mojang.brigadier.suggestion.SuggestionProvider<net.minecraft.commands.CommandSourceStack>)dev.neobridge.runtime.LateLink.stub(com.mojang.brigadier.suggestion.SuggestionProvider.class, null, CommandUtils.class, "net/neoforged/neoforge/server/command/CommandUtils", "suggestFromRegistry");
   }
   public static <T> java.util.Optional<net.minecraft.resources.ResourceKey<T>> getResourceKey(com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> p0, java.lang.String p1, net.minecraft.resources.ResourceKey<net.minecraft.core.Registry<T>> p2) {
      return (java.util.Optional<net.minecraft.resources.ResourceKey<T>>)dev.neobridge.runtime.LateLink.stub(java.util.Optional.class, null, CommandUtils.class, "net/neoforged/neoforge/server/command/CommandUtils", "getResourceKey");
   }
}
