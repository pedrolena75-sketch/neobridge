package net.neoforged.fml;

import dev.neobridge.NeoBridge;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

/** A fila de trabalho de um passo do arranque do Forge ({@code ModLoadingStage.X.getDeferredWorkQueue()}). */
public class DeferredWorkQueue {
   private final ModLoadingStage stage;

   DeferredWorkQueue(ModLoadingStage stage) {
      this.stage = stage;
   }

   public CompletableFuture<Void> enqueueWork(ModContainer container, Runnable work) {
      return this.enqueueWork(container, () -> {
         work.run();
         return null;
      });
   }

   public <T> CompletableFuture<T> enqueueWork(ModContainer container, Supplier<T> work) {
      CompletableFuture<T> result = new CompletableFuture<>();
      this.stage.submit(() -> {
         try {
            result.complete(work.get());
         } catch (Throwable t) {
            NeoBridge.LOG.error("O trabalho do mod {} para o passo {} rebentou", container.getModId(), this.stage, t);
            result.completeExceptionally(t);
         }
      });
      return result;
   }
}
