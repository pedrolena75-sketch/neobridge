package net.neoforged.fml.event.lifecycle;

import net.neoforged.fml.ModContainer;

public class InterModEnqueueEvent extends ParallelDispatchEvent {
   public InterModEnqueueEvent(ModContainer container) {
      super(container);
   }
}
