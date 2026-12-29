/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.registries;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.event.registry.DynamicRegistries;
import net.minecraft.core.Registry;
import net.minecraft.resources.RegistryDataLoader;
import net.minecraft.resources.ResourceKey;
import org.jetbrains.annotations.Nullable;

/**
 * Os registos que vem dos datapacks. No Fabric quem guarda essa lista e o DynamicRegistries, e ela ja traz os da
 * vanilla e os que os mods acrescentaram pelo DataPackRegistryEvent, que e para onde o NeoBridge os manda.
 */
public final class DataPackRegistriesHooks {
   private DataPackRegistriesHooks() {
   }

   public static List<RegistryDataLoader.RegistryData<?>> grabNetworkableRegistries(List<RegistryDataLoader.RegistryData<?>> list) {
      return list;
   }

   public static List<RegistryDataLoader.RegistryData<?>> getDataPackRegistries() {
      return DynamicRegistries.getDynamicRegistries();
   }

   public static Stream<RegistryDataLoader.RegistryData<?>> getDataPackRegistriesWithDimensions() {
      return Stream.concat(getDataPackRegistries().stream(), RegistryDataLoader.DIMENSION_REGISTRIES.stream());
   }

   /** O Fabric nao distingue os registos sincronizados dos outros, por isso aqui nao ha lista a dar. */
   public static Set<ResourceKey<? extends Registry<?>>> getSyncedCustomRegistries() {
      return Collections.emptySet();
   }

   @Nullable
   @SuppressWarnings("unchecked")
   public static <T> RegistryDataLoader.RegistryData<T> getSyncedRegistry(ResourceKey<? extends Registry<T>> registry) {
      for (RegistryDataLoader.RegistryData<?> data : getDataPackRegistries()) {
         if (data.key().equals(registry)) {
            return (RegistryDataLoader.RegistryData<T>)data;
         }
      }
      return null;
   }
}
