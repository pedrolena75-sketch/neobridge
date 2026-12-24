package net.neoforged.neoforge.server.timings;

public class ObjectTimings<T> {
   private java.lang.ref.WeakReference<T> object;
   private int[] rawTimingData;
   public ObjectTimings(T p0, int[] p1) {
   }
   public java.lang.ref.WeakReference<T> getObject() {
      return this.object;
   }
   public double getAverageTimings() {
      return 0.0D;
   }
}
