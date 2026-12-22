package net.neoforged.fml.event.lifecycle;

import net.neoforged.fml.ModContainer;

public class FMLCommonSetupEvent extends ParallelDispatchEvent {
   public FMLCommonSetupEvent(ModContainer container) {
      super(container);
   }
}
