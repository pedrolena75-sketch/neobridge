package net.neoforged.neoforge.registries;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

public class ModifyRegistriesEvent extends Event implements IModBusEvent {
   public Iterable<Registry<?>> getRegistries() {
      List<Registry<?>> out = new ArrayList<>();
      BuiltInRegistries.REGISTRY.forEach(out::add);
      return out;
   }

   @SuppressWarnings("unchecked")
   public <T> Registry<T> getRegistry(ResourceKey<? extends Registry<T>> key) {
      return (Registry<T>)BuiltInRegistries.REGISTRY.get(key.location());
   }
}
