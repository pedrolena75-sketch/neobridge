package net.neoforged.neoforge.server.timings;

public class TimeTracker<T> {
   public static final net.neoforged.neoforge.server.timings.TimeTracker<net.minecraft.world.level.block.entity.BlockEntity> BLOCK_ENTITY_UPDATE = null;
   public static final net.neoforged.neoforge.server.timings.TimeTracker<net.minecraft.world.entity.Entity> ENTITY_UPDATE = null;
   private boolean enabled;
   private int trackingDuration;
   private java.util.Map<T, int[]> timings;
   private java.lang.ref.WeakReference<T> currentlyTracking;
   private long trackTime;
   private long timing;
   public TimeTracker() {
   }
   public com.google.common.collect.ImmutableList<net.neoforged.neoforge.server.timings.ObjectTimings<T>> getTimingData() {
      return (com.google.common.collect.ImmutableList<net.neoforged.neoforge.server.timings.ObjectTimings<T>>)dev.neobridge.runtime.LateLink.stub(com.google.common.collect.ImmutableList.class, this, TimeTracker.class, "net/neoforged/neoforge/server/timings/TimeTracker", "getTimingData");
   }
   public void reset() {
   }
   public void trackEnd(T p0) {
   }
   public void enable(int p0) {
   }
   public void trackStart(T p0) {
   }
   private void trackEnd(T p0, long p1) {
   }
   private void trackStart(T p0, long p1) {
   }
}
