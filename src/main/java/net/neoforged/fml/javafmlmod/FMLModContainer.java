package net.neoforged.fml.javafmlmod;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;

/** Todos os contentores do NeoBridge sao FMLModContainer, como os mods Java no NeoForge. */
public class FMLModContainer extends ModContainer {
   public FMLModContainer(String modId, String displayName, String version, String description, IEventBus eventBus) {
      super(modId, displayName, version, description, eventBus);
   }

   @Override
   public IEventBus getEventBus() {
      return super.getEventBus();
   }
}
