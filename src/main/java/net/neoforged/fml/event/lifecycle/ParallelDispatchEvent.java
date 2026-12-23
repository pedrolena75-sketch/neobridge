package net.neoforged.fml.event.lifecycle;

import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.neoforged.fml.ModContainer;

public abstract class ParallelDispatchEvent extends ModLifecycleEvent {
   public ParallelDispatchEvent(ModContainer container) {
      super(container);
   }

   /**
    * O enqueueWork corre aqui mesmo, na thread do arranque, que e o que o NeoBridge pode garantir. O que mudou: se o
    * trabalho rebentar, a excecao sobe. Antes ia para um CompletableFuture falhado que ninguem olhava (o padrao normal
    * e chamar e esquecer), por isso o mod ficava meio registado, sem uma linha no log a dizer porque.
    */
   public CompletableFuture<Void> enqueueWork(Runnable work) {
      this.<Void>enqueueWork(() -> {
         work.run();
         return null;
      });
      return CompletableFuture.completedFuture(null);
   }

   public <T> CompletableFuture<T> enqueueWork(Supplier<T> work) {
      try {
         return CompletableFuture.completedFuture(work.get());
      } catch (Throwable t) {
         dev.neobridge.NeoBridge.LOG.error("enqueueWork do mod {} rebentou", this.getContainer().getModId(), t);
         throw t instanceof RuntimeException re ? re : new RuntimeException(t);
      }
   }
}
