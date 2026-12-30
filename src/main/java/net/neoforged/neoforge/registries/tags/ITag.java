package net.neoforged.neoforge.registries.tags;

import java.util.stream.Stream;
import net.minecraft.tags.TagKey;

/** Uma etiqueta de um registo, com os valores que tem agora. */
public interface ITag<V> extends Iterable<V> {
   TagKey<V> getKey();

   Stream<V> stream();

   boolean isEmpty();

   int size();

   boolean contains(V value);

   boolean isBound();
}
