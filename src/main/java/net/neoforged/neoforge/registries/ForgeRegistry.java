/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.registries;

import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;

/** O registo do Forge por numero, por cima do registo do jogo. */
public class ForgeRegistry<V> implements IForgeRegistry<V> {
   private final Registry<V> registry;

   ForgeRegistry(Registry<V> registry) {
      this.registry = registry;
   }

   @Override
   public Registry<V> neobridge$registry() {
      return this.registry;
   }

   public int getID(V value) {
      return this.registry.getId(value);
   }

   public int getID(ResourceLocation name) {
      return this.registry.getId(this.registry.getValue(name));
   }

   public V getValue(int id) {
      return this.registry.byId(id);
   }

   public ResourceKey<V> getKey(int id) {
      V value = this.registry.byId(id);
      return value == null ? null : this.registry.getResourceKey(value).orElse(null);
   }

   public V getRaw(ResourceLocation name) {
      return this.registry.getOptional(name).orElse(null);
   }

   public boolean isLocked() {
      return false;
   }

   public void freeze() {
   }

   public void unfreeze() {
   }
}
