package net.neoforged.neoforge.common;

import java.util.ArrayList;
import java.util.List;

public final class WorldWorkerManager {
   private static final List<WorldWorkerManager.IWorker> WORKERS = new ArrayList<>();
   private static long startTime = -1L;
   private static int index = 0;

   private WorldWorkerManager() {
   }

   public static synchronized void tick(boolean start) {
      if (start) {
         startTime = System.currentTimeMillis();
         return;
      }

      index = 0;
      WorldWorkerManager.IWorker task = getNext();
      if (task != null) {
         long time = 50L - (System.currentTimeMillis() - startTime);
         if (time < 10L) {
            time = 10L;
         }

         long end = System.currentTimeMillis() + time;

         while (System.currentTimeMillis() < end && task != null) {
            boolean again = task.doWork();
            if (!task.hasWork()) {
               remove(task);
               task = getNext();
            } else if (!again) {
               task = getNext();
            }
         }
      }
   }

   public static synchronized void addWorker(WorldWorkerManager.IWorker worker) {
      WORKERS.add(worker);
   }

   private static synchronized WorldWorkerManager.IWorker getNext() {
      return WORKERS.size() > index ? WORKERS.get(index++) : null;
   }

   private static synchronized void remove(WorldWorkerManager.IWorker worker) {
      WORKERS.remove(worker);
      index--;
   }

   public static synchronized void clear() {
      WORKERS.clear();
   }

   public interface IWorker {
      boolean hasWork();

      boolean doWork();
   }
}
