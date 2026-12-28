package net.neoforged.fml.event.lifecycle;

import net.neoforged.fml.ModContainer;

/** Logo a seguir ao construtor de cada mod. */
public class FMLConstructModEvent extends ParallelDispatchEvent {
   public FMLConstructModEvent(ModContainer container) {
      super(container);
   }
}
