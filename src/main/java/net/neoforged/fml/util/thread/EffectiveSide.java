/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.util.thread;

import net.neoforged.fml.LogicalSide;
import net.neoforged.fml.loading.FMLEnvironment;

public final class EffectiveSide {
   private EffectiveSide() {
   }

   public static LogicalSide get() {
      Thread thread = Thread.currentThread();
      if (thread.getThreadGroup() instanceof SidedThreadGroup group) {
         return group.getSide();
      }

      String name = thread.getName();
      if (name.equals("Server thread") || name.startsWith("Netty Server IO") || name.startsWith("Worker-Main")) {
         return LogicalSide.SERVER;
      }

      return FMLEnvironment.dist.isClient() ? LogicalSide.CLIENT : LogicalSide.SERVER;
   }
}
