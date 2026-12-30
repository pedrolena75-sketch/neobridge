/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.fml;

import java.util.concurrent.Executor;
import java.util.function.BinaryOperator;

public enum ThreadSelector implements BinaryOperator<Executor> {
   SYNC((sync, parallel) -> sync),
   PARALLEL((sync, parallel) -> parallel);

   private final BinaryOperator<Executor> selector;

   private ThreadSelector(final BinaryOperator<Executor> selector) {
      this.selector = selector;
   }

   public Executor apply(Executor sync, Executor parallel) {
      return this.selector.apply(sync, parallel);
   }
}
