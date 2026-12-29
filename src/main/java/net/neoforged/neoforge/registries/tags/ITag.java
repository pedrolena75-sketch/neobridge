/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.registries.tags;

import java.util.Iterator;
import java.util.Optional;
import java.util.stream.Stream;
import net.minecraft.Util;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;

/** Uma etiqueta como o Forge a mostra: os proprios valores, em vez de Holders. Le sempre a do jogo, que muda com o /reload. */
public interface ITag<V> extends Iterable<V> {
   Registry<V> neobridge$registry();

   TagKey<V> getKey();

   private Optional<HolderSet.Named<V>> set() {
      return this.neobridge$registry().get(this.getKey());
   }

   default Stream<V> stream() {
      return this.set().stream().flatMap(HolderSet::stream).map(Holder::value);
   }

   default boolean isEmpty() {
      return this.size() == 0;
   }

   default int size() {
      return this.set().map(HolderSet::size).orElse(0);
   }

   default boolean contains(V value) {
      return this.neobridge$registry().wrapAsHolder(value).is(this.getKey());
   }

   default Optional<V> getRandomElement(RandomSource random) {
      return Util.getRandomSafe(this.stream().toList(), random);
   }

   default boolean isBound() {
      return this.set().isPresent();
   }

   @Override
   default Iterator<V> iterator() {
      return this.stream().iterator();
   }
}
