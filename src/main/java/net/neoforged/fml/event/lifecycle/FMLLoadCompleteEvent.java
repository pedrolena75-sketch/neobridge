package net.neoforged.fml.event.lifecycle;

import net.neoforged.fml.ModContainer;

public class FMLLoadCompleteEvent extends ParallelDispatchEvent {
   public FMLLoadCompleteEvent(ModContainer container) {
      super(container);
   }
}
