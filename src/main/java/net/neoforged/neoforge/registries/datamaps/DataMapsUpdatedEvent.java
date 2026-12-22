package net.neoforged.neoforge.registries.datamaps;

import java.util.function.Consumer;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.Event;

/** Os data maps de um registro foram (re)carregados: o Mekanism aplica aqui os atributos dos quimicos. */
public class DataMapsUpdatedEvent extends Event {
   private final RegistryAccess registryAccess;
   private final Registry<?> registry;
   private final DataMapsUpdatedEvent.UpdateCause cause;

   public DataMapsUpdatedEvent(RegistryAccess registryAccess, Registry<?> registry, DataMapsUpdatedEvent.UpdateCause cause) {
      this.registryAccess = registryAccess;
      this.registry = registry;
      this.cause = cause;
   }

   public RegistryAccess getRegistries() {
      return this.registryAccess;
   }

   public Registry<?> getRegistry() {
      return this.registry;
   }

   public ResourceKey<? extends Registry<?>> getRegistryKey() {
      return this.registry.key();
   }

   @SuppressWarnings("unchecked")
   public <T> void ifRegistry(ResourceKey<Registry<T>> type, Consumer<Registry<T>> consumer) {
      if (this.registry.key() == type || this.registry.key().equals(type)) {
         consumer.accept((Registry<T>)this.registry);
      }
   }

   public DataMapsUpdatedEvent.UpdateCause getCause() {
      return this.cause;
   }

   public enum UpdateCause {
      CLIENT_SYNC,
      SERVER_RELOAD
   }
}
