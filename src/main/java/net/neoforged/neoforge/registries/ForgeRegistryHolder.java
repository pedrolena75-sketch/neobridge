/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.registries;

import dev.neobridge.registry.ExtraRegistries;
import java.util.function.Supplier;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;

/** O DeferredRegister.RegistryHolder do Forge: um registo que pode ainda nao existir quando o mod guarda a referencia. */
public class ForgeRegistryHolder<V> implements Supplier<IForgeRegistry<V>> {
   private final ResourceKey<? extends Registry<V>> key;

   ForgeRegistryHolder(ResourceKey<? extends Registry<V>> key) {
      this.key = key;
   }

   public ResourceKey<? extends Registry<V>> getRegistryKey() {
      return this.key;
   }

   public ResourceKey<? extends Registry<V>> getKey() {
      return this.key;
   }

   public net.minecraft.resources.ResourceLocation getRegistryName() {
      return this.key.location();
   }

   @SuppressWarnings("unchecked")
   @Override
   public IForgeRegistry<V> get() {
      Registry<V> found = (Registry<V>)BuiltInRegistries.REGISTRY.getValue(this.key.location());
      Registry<V> registry = found != null ? found : (Registry<V>)ExtraRegistries.get(this.key.location());
      return registry == null ? null : () -> registry;
   }
}
