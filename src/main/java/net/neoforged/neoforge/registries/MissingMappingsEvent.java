/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.registries;

import java.util.Collection;
import java.util.List;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.Event;

/**
 * No Forge, um mod diz aqui para onde foram os blocos e itens que mudou de nome.
 *
 * <p>shortcut: ninguem o dispara. Quem trata ids em falta num mundo e o Fabric, e so ao abrir mundos de versoes antigas
 * do mod e que isto faz falta; nesse caso ligar ao RegistryAliases.
 */
public class MissingMappingsEvent extends Event {
   private final ResourceKey<? extends Registry<?>> key;
   private final IForgeRegistry<?> registry;
   private final Collection<Mapping<?>> mappings;

   public MissingMappingsEvent(ResourceKey<? extends Registry<?>> key, IForgeRegistry<?> registry, Collection<Mapping<?>> mappings) {
      this.key = key;
      this.registry = registry;
      this.mappings = mappings;
   }

   public ResourceKey<? extends Registry<?>> getKey() {
      return this.key;
   }

   public IForgeRegistry<?> getRegistry() {
      return this.registry;
   }

   public <T> List<Mapping<T>> getMappings(ResourceKey<? extends Registry<T>> registryKey, String namespace) {
      return this.getAllMappings(registryKey).stream().filter(mapping -> mapping.getKey().getNamespace().equals(namespace)).toList();
   }

   @SuppressWarnings("unchecked")
   public <T> List<Mapping<T>> getAllMappings(ResourceKey<? extends Registry<T>> registryKey) {
      return this.key.equals(registryKey) ? List.copyOf((Collection<Mapping<T>>)(Collection<?>)this.mappings) : List.of();
   }

   public static class Mapping<T> implements Comparable<Mapping<T>> {
      private final IForgeRegistry<T> registry;
      private final ResourceLocation key;
      private final int id;

      public Mapping(IForgeRegistry<T> registry, IForgeRegistry<T> pool, ResourceLocation key, int id) {
         this.registry = registry;
         this.key = key;
         this.id = id;
      }

      public void ignore() {
      }

      public void warn() {
      }

      public void fail() {
      }

      public void remap(T target) {
      }

      public IForgeRegistry<T> getRegistry() {
         return this.registry;
      }

      public ResourceLocation getKey() {
         return this.key;
      }

      public int getId() {
         return this.id;
      }

      @Override
      public int compareTo(Mapping<T> other) {
         return this.key.compareTo(other.key);
      }
   }
}
