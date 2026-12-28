package net.neoforged.neoforge.server.timings;

public class ObjectTimings<T> {
   private java.lang.ref.WeakReference<T> object;
   private int[] rawTimingData;
   public ObjectTimings(T p0, int[] p1) {
      this.object = new java.lang.ref.WeakReference<>(p0);
      this.rawTimingData = p1;
   }
   public java.lang.ref.WeakReference<T> getObject() {
      return this.object;
   }
   public double getAverageTimings() {
      double sum = 0.0;
      for (int data : this.rawTimingData) {
         sum += data;
      }
      return sum / this.rawTimingData.length;
   }
}
