/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.server;

import net.minecraft.server.MinecraftServer;

public final class ServerLifecycleHooks {
   private static volatile MinecraftServer currentServer;

   private ServerLifecycleHooks() {
   }

   public static MinecraftServer getCurrentServer() {
      return currentServer;
   }

   public static void neobridge$setServer(MinecraftServer server) {
      currentServer = server;
   }
}
