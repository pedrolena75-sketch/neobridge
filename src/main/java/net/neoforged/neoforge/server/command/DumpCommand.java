/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.server.command;

class DumpCommand {
   private static final org.slf4j.Logger LOGGER = null;
   private static final net.minecraft.resources.ResourceKey<net.minecraft.core.Registry<net.minecraft.core.Registry<?>>> ROOT_REGISTRY_KEY = null;
   private static final java.lang.String ALPHABETICAL_SORT_PARAM = null;
   private static final java.lang.String PRINT_NUMERIC_ID_PARAM = null;
   private static final com.mojang.brigadier.exceptions.DynamicCommandExceptionType UNKNOWN_REGISTRY = null;
   DumpCommand() {
   }
   public static com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?> register() {
      return (com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?>)dev.neobridge.runtime.LateLink.stub(com.mojang.brigadier.builder.ArgumentBuilder.class, null, DumpCommand.class, "net/neoforged/neoforge/server/command/DumpCommand", "register");
   }
   private static int dumpRegistry(com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> p0, boolean p1, boolean p2) {
      return 0;
   }
   private static java.util.List<net.minecraft.resources.ResourceLocation> getSortedRegistryKeys(boolean p0, boolean p1, net.minecraft.core.Registry<?> p2) {
      return (java.util.List<net.minecraft.resources.ResourceLocation>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, null, DumpCommand.class, "net/neoforged/neoforge/server/command/DumpCommand", "getSortedRegistryKeys");
   }
}
