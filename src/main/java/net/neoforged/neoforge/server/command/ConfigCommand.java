/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.server.command;

public class ConfigCommand {
   public ConfigCommand() {
   }
   public static void onClientCommandsRegister(net.neoforged.neoforge.client.event.RegisterClientCommandsEvent p0) {
   }
   public static void register(com.mojang.brigadier.CommandDispatcher<net.minecraft.commands.CommandSourceStack> p0) {
   }

   public enum ServerModConfigType {
      COMMON, SERVER;
      private ServerModConfigType() {
      }
      public java.lang.String extension() {
         return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, ConfigCommand.ServerModConfigType.class, "net/neoforged/neoforge/server/command/ConfigCommand$ServerModConfigType", "extension");
      }
   }

   public static class ShowFile {
      public ShowFile() {
      }
      static com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?> register() {
         return (com.mojang.brigadier.builder.ArgumentBuilder<net.minecraft.commands.CommandSourceStack, ?>)dev.neobridge.runtime.LateLink.stub(com.mojang.brigadier.builder.ArgumentBuilder.class, null, ConfigCommand.ShowFile.class, "net/neoforged/neoforge/server/command/ConfigCommand$ShowFile", "register");
      }
      private static int showFile(com.mojang.brigadier.context.CommandContext<net.minecraft.commands.CommandSourceStack> p0) {
         return 0;
      }
   }
}
