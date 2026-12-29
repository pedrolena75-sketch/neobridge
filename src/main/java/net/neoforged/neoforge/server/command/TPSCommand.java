/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.server.command;

class TPSCommand {
   private static final java.text.DecimalFormat TIME_FORMATTER = null;
   private static final long[] UNLOADED = null;
   TPSCommand() {
   }
   static com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?> register() {
      return (com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?>)dev.neobridge.runtime.LateLink.stub(com.mojang.brigadier.builder.ArgumentBuilder.class, null, TPSCommand.class, "net/neoforged/neoforge/server/command/TPSCommand", "register");
   }
   private static int sendTime(com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> p0, net.minecraft.server.level.ServerLevel p1) {
      return 0;
   }
   private static net.minecraft.network.chat.Component createComponent(net.minecraft.server.MinecraftServer p0, net.minecraft.server.level.ServerLevel p1) {
      return (net.minecraft.network.chat.Component)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.chat.Component.class, null, TPSCommand.class, "net/neoforged/neoforge/server/command/TPSCommand", "createComponent");
   }
   private static int calculateTPSColor(net.minecraft.world.TickRateManager p0, double p1) {
      return 0;
   }
}
