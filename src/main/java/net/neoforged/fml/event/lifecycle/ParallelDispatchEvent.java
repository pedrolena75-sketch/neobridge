package net.neoforged.fml.event.lifecycle;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.neoforged.fml.ModContainer;

public abstract class ParallelDispatchEvent extends ModLifecycleEvent {
   public ParallelDispatchEvent(ModContainer container) {
      super(container);
   }

   public CompletableFuture<Void> enqueueWork(Runnable work) {
      try {
         work.run();
         return CompletableFuture.completedFuture(null);
      } catch (Throwable var3) {
         return CompletableFuture.failedFuture(var3);
      }
   }

   public <T> CompletableFuture<T> enqueueWork(Supplier<T> work) {
      try {
         return CompletableFuture.completedFuture(work.get());
      } catch (Throwable var3) {
         return CompletableFuture.failedFuture(var3);
      }
   }
}
