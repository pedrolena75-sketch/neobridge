package net.neoforged.neoforge.registries.datamaps;

import dev.neobridge.registry.DataMapLoader;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

public class RegisterDataMapTypesEvent extends Event implements IModBusEvent {
   public <T, R> void register(DataMapType<R, T> type) {
      DataMapLoader.register(type);
   }
}
