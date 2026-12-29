/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.event.lifecycle;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.neoforged.fml.ModContainer;

public abstract class ParallelDispatchEvent extends ModLifecycleEvent {
   public ParallelDispatchEvent(ModContainer container) {
      super(container);
   }

   /**
    * Como no FML: o trabalho corre na thread do arranque, depois de todos os mods terem recebido este evento (o Xaero's
    * Minimap conta com o XaeroLib ja pronto). Se rebentar, o mod fica desativado com o erro no log, em vez de ir para um
    * CompletableFuture falhado que ninguem olha.
    */
   public CompletableFuture<Void> enqueueWork(Runnable work) {
      return this.enqueueWork(() -> {
         work.run();
         return null;
      });
   }

   public <T> CompletableFuture<T> enqueueWork(Supplier<T> work) {
      CompletableFuture<T> later = new CompletableFuture<>();
      if (dev.neobridge.NeoModManager.defer(this.getContainer(), () -> later.complete(work.get()))) {
         return later;
      }

      try {
         return CompletableFuture.completedFuture(work.get());
      } catch (Throwable t) {
         dev.neobridge.NeoBridge.LOG.error("enqueueWork do mod {} rebentou", this.getContainer().getModId(), t);
         throw t instanceof RuntimeException re ? re : new RuntimeException(t);
      }
   }
}
