/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

/** O trabalho adiado corre quando o evento em curso acaba de passar por todos os mods (ver ParallelDispatchEvent). */
public class DeferredWorkQueue {
   public DeferredWorkQueue(ModLoadingStage stage) {
   }

   public static Optional<DeferredWorkQueue> lookup(Optional<ModLoadingStage> stage) {
      return stage.map(ModLoadingStage::getDeferredWorkQueue);
   }

   public void runTasks() {
   }

   public CompletableFuture<Void> enqueueWork(ModContainer container, Runnable work) {
      return this.enqueueWork(container, () -> {
         work.run();
         return null;
      });
   }

   public <T> CompletableFuture<T> enqueueWork(ModContainer container, Supplier<T> work) {
      return new net.neoforged.fml.event.lifecycle.FMLConstructModEvent(container).enqueueWork(work);
   }
}
