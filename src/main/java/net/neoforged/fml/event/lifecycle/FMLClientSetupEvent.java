package net.neoforged.fml.event.lifecycle;

import net.neoforged.fml.ModContainer;

public class FMLClientSetupEvent extends ParallelDispatchEvent {
   public FMLClientSetupEvent(ModContainer container) {
      super(container);
   }
}
