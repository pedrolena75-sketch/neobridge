package net.neoforged.neoforge.event.level;

public class SleepFinishedTimeEvent extends net.neoforged.neoforge.event.level.LevelEvent {
   private long newTime;
   private long minTime;
   public SleepFinishedTimeEvent(net.minecraft.server.level.ServerLevel p0, long p1, long p2) {
      super(p0);
      this.minTime = p2;
      this.newTime = p1;
   }
   public long getNewTime() {
      return this.newTime;
   }
   public boolean setTimeAddition(long p0) {
      if (p0 < this.minTime) {
         return false;
      }
      this.newTime = p0;
      return true;
   }
}
