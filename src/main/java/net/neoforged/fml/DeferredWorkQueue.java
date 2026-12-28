package net.neoforged.fml;

import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;

/** Aqui os mods arrancam um de cada vez na thread principal: o trabalho nao precisa de esperar, corre logo. */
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
