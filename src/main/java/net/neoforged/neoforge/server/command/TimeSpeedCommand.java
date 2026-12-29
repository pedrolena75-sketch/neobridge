/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.server.command;

class TimeSpeedCommand {
   TimeSpeedCommand() {
   }
   static com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?> register() {
      return (com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?>)dev.neobridge.runtime.LateLink.stub(com.mojang.brigadier.builder.ArgumentBuilder.class, null, TimeSpeedCommand.class, "net/neoforged/neoforge/server/command/TimeSpeedCommand", "register");
   }
   private static int query(net.minecraft.commands.CommandSourceStack p0) {
      return 0;
   }
   private static net.minecraft.network.chat.Component levelName(net.minecraft.commands.CommandSourceStack p0) {
      return (net.minecraft.network.chat.Component)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.chat.Component.class, null, TimeSpeedCommand.class, "net/neoforged/neoforge/server/command/TimeSpeedCommand", "levelName");
   }
   private static float minutes(float p0) {
      return 0.0F;
   }
   private static int setSpeed(net.minecraft.commands.CommandSourceStack p0, float p1) {
      return 0;
   }
   private static int setDaylength(net.minecraft.commands.CommandSourceStack p0, int p1) {
      return 0;
   }
   private static int setDefault(net.minecraft.commands.CommandSourceStack p0) {
      return 0;
   }
}
