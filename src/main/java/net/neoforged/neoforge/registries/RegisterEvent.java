package net.neoforged.neoforge.registries;

import java.util.function.Consumer;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

public class RegisterEvent extends Event implements IModBusEvent {
   private final ResourceKey<? extends Registry<?>> registryKey;
   private final Registry<?> registry;

   public RegisterEvent(ResourceKey<? extends Registry<?>> registryKey, Registry<?> registry) {
      this.registryKey = registryKey;
      this.registry = registry;
   }

   public <T> void register(ResourceKey<? extends Registry<T>> registryKey, ResourceLocation name, Supplier<T> valueSupplier) {
      if (this.registryKey.equals(registryKey)) {
         Registry.register((Registry<T>)this.registry, name, valueSupplier.get());
      }
   }

   public <T> void register(ResourceKey<? extends Registry<T>> registryKey, Consumer<RegisterEvent.RegisterHelper<T>> consumer) {
      if (this.registryKey.equals(registryKey)) {
         Registry<T> typed = (Registry<T>)this.registry;
         consumer.accept((name, value) -> Registry.register(typed, name, value));
      }
   }

   public ResourceKey<? extends Registry<?>> getRegistryKey() {
      return this.registryKey;
   }

   /** Os dois nomes que o Forge lhe da. */
   @SuppressWarnings("unchecked")
   public <T> IForgeRegistry<T> getForgeRegistry() {
      return () -> (Registry<T>)this.registry;
   }

   @SuppressWarnings("unchecked")
   public <T> Registry<T> getVanillaRegistry() {
      return (Registry<T>)this.registry;
   }

   public Registry<?> getRegistry() {
      return this.registry;
   }

   public <T> Registry<T> getRegistry(ResourceKey<? extends Registry<T>> key) {
      return (Registry<T>)(key.equals(this.registryKey) ? this.registry : null);
   }

   @FunctionalInterface
   public interface RegisterHelper<T> {
      void register(ResourceLocation var1, T var2);

      default void register(ResourceKey<T> key, T value) {
         this.register(key.location(), value);
      }
   }
}
