package net.neoforged.fml.util.thread;

import net.neoforged.fml.LogicalSide;

public final class SidedThreadGroup extends ThreadGroup {
   private final LogicalSide side;

   SidedThreadGroup(LogicalSide side) {
      super(side.name());
      this.side = side;
   }

   public LogicalSide getSide() {
      return this.side;
   }
}
