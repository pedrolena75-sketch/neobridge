package net.neoforged.neoforge.registries;

import com.mojang.serialization.Codec;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;

public abstract class DataPackRegistryEvent extends Event implements IModBusEvent {
   /** Registros de datapack: traduzidos para DynamicRegistries do Fabric. */
   public static final class NewRegistry extends DataPackRegistryEvent {
      public <T> void dataPackRegistry(ResourceKey<Registry<T>> registryKey, Codec<T> codec) {
         DynamicRegistries.register(registryKey, codec);
      }

      public <T> void dataPackRegistry(ResourceKey<Registry<T>> registryKey, Codec<T> codec, Codec<T> networkCodec) {
         if (networkCodec != null) {
            DynamicRegistries.registerSynced(registryKey, codec, networkCodec);
         } else {
            DynamicRegistries.register(registryKey, codec);
         }
      }

      public <T> void dataPackRegistry(ResourceKey<Registry<T>> registryKey, Codec<T> codec, Codec<T> networkCodec, Consumer<RegistryBuilder<T>> consumer) {
         this.dataPackRegistry(registryKey, codec, networkCodec);
      }
   }
}
