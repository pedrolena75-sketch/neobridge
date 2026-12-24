package net.neoforged.neoforge.network.filters;

class CommandTreeCleaner {
   CommandTreeCleaner() {
   }
   public static <S> com.mojang.brigadier.tree.RootCommandNode<S> cleanArgumentTypes(com.mojang.brigadier.tree.RootCommandNode<S> p0, java.util.function.Predicate<com.mojang.brigadier.arguments.ArgumentType<?>> p1) {
      return (com.mojang.brigadier.tree.RootCommandNode<S>)dev.neobridge.runtime.LateLink.stub(com.mojang.brigadier.tree.RootCommandNode.class, null, CommandTreeCleaner.class, "net/neoforged/neoforge/network/filters/CommandTreeCleaner", "cleanArgumentTypes");
   }
   private static <S> com.mojang.brigadier.tree.CommandNode<S> processCommandNode(com.mojang.brigadier.tree.CommandNode<S> p0, java.util.function.Predicate<com.mojang.brigadier.tree.CommandNode<?>> p1, java.util.Map<com.mojang.brigadier.tree.CommandNode<S>, com.mojang.brigadier.tree.CommandNode<S>> p2) {
      return (com.mojang.brigadier.tree.CommandNode<S>)dev.neobridge.runtime.LateLink.stub(com.mojang.brigadier.tree.CommandNode.class, null, CommandTreeCleaner.class, "net/neoforged/neoforge/network/filters/CommandTreeCleaner", "processCommandNode");
   }
   private static <S> com.mojang.brigadier.tree.CommandNode<S> cloneNode(com.mojang.brigadier.tree.CommandNode<S> p0, java.util.function.Predicate<com.mojang.brigadier.tree.CommandNode<?>> p1, java.util.Map<com.mojang.brigadier.tree.CommandNode<S>, com.mojang.brigadier.tree.CommandNode<S>> p2) {
      return (com.mojang.brigadier.tree.CommandNode<S>)dev.neobridge.runtime.LateLink.stub(com.mojang.brigadier.tree.CommandNode.class, null, CommandTreeCleaner.class, "net/neoforged/neoforge/network/filters/CommandTreeCleaner", "cloneNode");
   }
}
