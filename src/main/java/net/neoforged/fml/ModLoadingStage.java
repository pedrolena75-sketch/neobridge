package net.neoforged.fml;

import java.util.ArrayDeque;
import java.util.Queue;

/** Os passos do arranque, como o Forge os nomeia. Cada um tem a sua fila de trabalho, que corre quando ele acaba. */
public enum ModLoadingStage {
   ERROR,
   VALIDATE,
   CONSTRUCT,
   COMMON_SETUP,
   SIDED_SETUP,
   ENQUEUE_IMC,
   PROCESS_IMC,
   COMPLETE,
   DONE;

   private final DeferredWorkQueue queue = new DeferredWorkQueue(this);
   private final Queue<Runnable> pending = new ArrayDeque<>();
   private boolean over;

   public DeferredWorkQueue getDeferredWorkQueue() {
      return this.queue;
   }

   /** Guarda o trabalho para o fim deste passo, ou corre-o ja se o passo passou. */
   void submit(Runnable work) {
      synchronized (this) {
         if (!this.over) {
            this.pending.add(work);
            return;
         }
      }

      work.run();
   }

   /** Este passo e os de tras acabaram. */
   public static void neobridge$finished(ModLoadingStage last) {
      for (ModLoadingStage stage : values()) {
         if (stage.ordinal() <= last.ordinal()) {
            synchronized (stage) {
               stage.over = true;
            }

            for (Runnable work; (work = stage.pending.poll()) != null; ) {
               work.run();
            }
         }
      }
   }
}
