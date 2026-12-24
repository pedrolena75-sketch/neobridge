package net.neoforged.fml.loading.progress;

/** Ponte: ver ProgressMeter. */
public final class StartupNotificationManager {
   private StartupNotificationManager() {}

   public static ProgressMeter prependProgressBar(String label, int size) {
      return new ProgressMeter(label);
   }

   public static ProgressMeter addProgressBar(String label, int size) {
      return new ProgressMeter(label);
   }
}
