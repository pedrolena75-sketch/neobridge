package net.neoforged.neoforge.registries.tags;

import java.util.Iterator;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;

/** As etiquetas de um registo ({@code IForgeRegistry.tags()}), por cima das do jogo. */
public interface ITagManager<V> extends Iterable<ITag<V>> {
   Registry<V> neobridge$registry();

   default TagKey<V> createTagKey(ResourceLocation location) {
      return TagKey.create(this.neobridge$registry().key(), location);
   }

   default boolean isKnownTagName(TagKey<V> name) {
      return this.neobridge$registry().getTag(name).isPresent();
   }

   default Stream<TagKey<V>> getTagNames() {
      return this.neobridge$registry().getTagNames();
   }

   default Stream<ITag<V>> stream() {
      return this.getTagNames().map(this::getTag);
   }

   @Override
   default Iterator<ITag<V>> iterator() {
      return this.stream().iterator();
   }

   default ITag<V> getTag(TagKey<V> name) {
      Registry<V> registry = this.neobridge$registry();
      return new ITag<>() {
         @Override
         public TagKey<V> getKey() {
            return name;
         }

         @Override
         public Stream<V> stream() {
            return registry.getTag(name).stream().flatMap(set -> set.stream()).map(Holder::value);
         }

         @Override
         public boolean isEmpty() {
            return this.size() == 0;
         }

         @Override
         public int size() {
            return registry.getTag(name).map(set -> set.size()).orElse(0);
         }

         @Override
         public boolean contains(V value) {
            return registry.wrapAsHolder(value).is(name);
         }

         @Override
         public boolean isBound() {
            return registry.getTag(name).isPresent();
         }

         @Override
         public Iterator<V> iterator() {
            return this.stream().iterator();
         }
      };
   }
}
