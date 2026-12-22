package net.neoforged.fml.event.lifecycle;

import net.neoforged.fml.ModContainer;

public class FMLDedicatedServerSetupEvent extends ParallelDispatchEvent {
   public FMLDedicatedServerSetupEvent(ModContainer container) {
      super(container);
   }
}
