/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.registries.tags;

import java.util.Iterator;
import java.util.Optional;
import java.util.Set;
import java.util.function.Supplier;
import java.util.stream.Stream;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;

/** As etiquetas de um registo, a maneira do Forge (ForgeRegistries.X.tags()). */
public interface ITagManager<V> extends Iterable<ITag<V>> {
   Registry<V> neobridge$registry();

   default ITag<V> getTag(TagKey<V> key) {
      Registry<V> registry = this.neobridge$registry();
      return new ITag<>() {
         @Override
         public Registry<V> neobridge$registry() {
            return registry;
         }

         @Override
         public TagKey<V> getKey() {
            return key;
         }
      };
   }

   default Optional<IReverseTag<V>> getReverseTag(V value) {
      return this.neobridge$registry().getResourceKey(value).flatMap(this.neobridge$registry()::get).map(holder -> holder::tags);
   }

   default boolean isKnownTagName(TagKey<V> key) {
      return this.neobridge$registry().get(key).isPresent();
   }

   default Stream<ITag<V>> stream() {
      return this.getTagNames().map(this::getTag);
   }

   default Stream<TagKey<V>> getTagNames() {
      return this.neobridge$registry().getTags().map(HolderSet.Named::key);
   }

   default TagKey<V> createTagKey(ResourceLocation id) {
      return TagKey.create(this.neobridge$registry().key(), id);
   }

   /** shortcut: os valores por omissao nao entram na etiqueta; ligar ao carregamento das etiquetas se um mod depender deles. */
   default TagKey<V> createOptionalTagKey(ResourceLocation id, Set<? extends Supplier<V>> defaults) {
      return this.createTagKey(id);
   }

   default void addOptionalTagDefaults(TagKey<V> key, Set<? extends Supplier<V>> defaults) {
   }

   @Override
   default Iterator<ITag<V>> iterator() {
      return this.stream().iterator();
   }
}
