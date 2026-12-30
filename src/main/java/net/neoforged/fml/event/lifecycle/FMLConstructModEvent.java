package net.neoforged.fml.event.lifecycle;

import net.neoforged.fml.ModContainer;

/** Logo depois de os construtores correrem e antes de os registos abrirem. */
public class FMLConstructModEvent extends ParallelDispatchEvent {
   public FMLConstructModEvent(ModContainer container) {
      super(container);
   }
}
