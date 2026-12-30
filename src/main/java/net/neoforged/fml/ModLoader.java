package net.neoforged.fml;

import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

public final class ModLoader {
   private static final ModLoader INSTANCE = new ModLoader();

   private ModLoader() {
   }

   /** Do Forge, onde o carregador e um objeto. */
   public static ModLoader get() {
      return INSTANCE;
   }

   public void addWarning(ModLoadingWarning warning) {
      dev.neobridge.NeoBridge.LOG.warn("Aviso de mod: {}", warning.formatToString());
   }

   /** Publica o evento no barramento de cada mod NeoForge carregado. */
   public static <T extends Event & IModBusEvent> void postEvent(T event) {
      for (ModContainer container : ModList.get().neobridge$containers()) {
         container.getEventBus().post(event);
      }
   }

   public static <T extends Event & IModBusEvent> T postEventWithReturn(T event) {
      postEvent(event);
      return event;
   }

   public static boolean hasErrors() {
      return false;
   }
}
