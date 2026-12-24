package net.neoforged.neoforge.server.command;

public final class CommandHelper {
   private CommandHelper() {
   }
   public static <S, T> void mergeCommandNode(com.mojang.brigadier.tree.CommandNode<S> p0, com.mojang.brigadier.tree.CommandNode<T> p1, java.util.Map<com.mojang.brigadier.tree.CommandNode<S>, com.mojang.brigadier.tree.CommandNode<T>> p2, S p3, com.mojang.brigadier.Command<T> p4, java.util.function.Function<com.mojang.brigadier.suggestion.SuggestionProvider<S>, com.mojang.brigadier.suggestion.SuggestionProvider<T>> p5) {
   }
   private static <S, T> com.mojang.brigadier.tree.CommandNode<T> toResult(com.mojang.brigadier.tree.CommandNode<S> p0, java.util.Map<com.mojang.brigadier.tree.CommandNode<S>, com.mojang.brigadier.tree.CommandNode<T>> p1, S p2, com.mojang.brigadier.Command<T> p3, java.util.function.Function<com.mojang.brigadier.suggestion.SuggestionProvider<S>, com.mojang.brigadier.suggestion.SuggestionProvider<T>> p4) {
      return (com.mojang.brigadier.tree.CommandNode<T>)dev.neobridge.runtime.LateLink.stub(com.mojang.brigadier.tree.CommandNode.class, null, CommandHelper.class, "net/neoforged/neoforge/server/command/CommandHelper", "toResult");
   }
}
