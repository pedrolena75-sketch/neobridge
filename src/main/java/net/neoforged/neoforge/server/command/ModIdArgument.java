/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.server.command;

public class ModIdArgument implements com.mojang.brigadier.arguments.ArgumentType<java.lang.String> {
   private static final java.util.List<java.lang.String> EXAMPLES = null;
   public ModIdArgument() {
   }
   public static net.neoforged.neoforge.server.command.ModIdArgument modIdArgument() {
      return (net.neoforged.neoforge.server.command.ModIdArgument)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.server.command.ModIdArgument.class, null, ModIdArgument.class, "net/neoforged/neoforge/server/command/ModIdArgument", "modIdArgument");
   }
   public java.lang.String parse(com.mojang.brigadier.StringReader p0) {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, ModIdArgument.class, "net/neoforged/neoforge/server/command/ModIdArgument", "parse");
   }
   public <S> java.util.concurrent.CompletableFuture<com.mojang.brigadier.suggestion.Suggestions> listSuggestions(com.mojang.brigadier.context.CommandContext<S> p0, com.mojang.brigadier.suggestion.SuggestionsBuilder p1) {
      return (java.util.concurrent.CompletableFuture<com.mojang.brigadier.suggestion.Suggestions>)dev.neobridge.runtime.LateLink.stub(java.util.concurrent.CompletableFuture.class, this, ModIdArgument.class, "net/neoforged/neoforge/server/command/ModIdArgument", "listSuggestions");
   }
   public java.util.Collection<java.lang.String> getExamples() {
      return (java.util.Collection<java.lang.String>)dev.neobridge.runtime.LateLink.stub(java.util.Collection.class, this, ModIdArgument.class, "net/neoforged/neoforge/server/command/ModIdArgument", "getExamples");
   }
}
