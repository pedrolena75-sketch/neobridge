/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.registries.tags;

import java.util.stream.Stream;
import net.minecraft.tags.TagKey;

/** As etiquetas em que um valor esta. */
public interface IReverseTag<V> {
   Stream<TagKey<V>> getTagKeys();

   default boolean containsTag(TagKey<V> key) {
      return this.getTagKeys().anyMatch(key::equals);
   }

   default boolean containsTag(ITag<V> tag) {
      return this.containsTag(tag.getKey());
   }
}
