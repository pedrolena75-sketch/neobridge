/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml;

import java.util.concurrent.Executor;
import java.util.concurrent.ForkJoinPool;

/**
 * Ponte: os executores do FML. O paralelo e o pool comum; o sincrono corre na propria thread, que e o que o
 * NeoForge garante para o executor sincrono.
 */
public final class ModWorkManager {
   private ModWorkManager() {}

   public static Executor parallelExecutor() {
      return ForkJoinPool.commonPool();
   }

   public static Executor syncExecutor() {
      return Runnable::run;
   }
}
