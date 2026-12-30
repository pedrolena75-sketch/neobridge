/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.util.thread;

import net.neoforged.fml.LogicalSide;

public final class SidedThreadGroup extends ThreadGroup implements java.util.concurrent.ThreadFactory {
   private final LogicalSide side;

   SidedThreadGroup(LogicalSide side) {
      super(side.name());
      this.side = side;
   }

   public LogicalSide getSide() {
      return this.side;
   }

   @Override
   public Thread newThread(Runnable runnable) {
      return new Thread(this, runnable);
   }
}
