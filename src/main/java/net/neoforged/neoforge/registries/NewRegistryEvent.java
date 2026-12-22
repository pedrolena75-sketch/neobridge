package net.neoforged.neoforge.registries;

import net.minecraft.core.Registry;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

public class NewRegistryEvent extends Event implements IModBusEvent {
   public <T> Registry<T> create(RegistryBuilder<T> builder) {
      return builder.create();
   }

   // Os registros do RegistryBuilder ja sao registrados no Fabric ao serem criados.
   public void register(Registry<?> registry) {
   }
}
