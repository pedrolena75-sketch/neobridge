package net.neoforged.neoforge.registries.datamaps;

import com.mojang.datafixers.util.Either;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.core.Registry;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.TagKey;

/** Decide o que fica quando dois datapacks dao valores ao mesmo elemento. */
@FunctionalInterface
public interface DataMapValueMerger<R, T> {
   T merge(Registry<R> registry, Either<TagKey<R>, ResourceKey<R>> first, T firstValue, Either<TagKey<R>, ResourceKey<R>> second, T secondValue);

   /** Ganha o ultimo. */
   static <T, R> DataMapValueMerger<R, T> defaultMerger() {
      return (registry, first, firstValue, second, secondValue) -> secondValue;
   }

   static <T, R> DataMapValueMerger<R, List<T>> listMerger() {
      return (registry, first, firstValue, second, secondValue) -> {
         List<T> merged = new ArrayList<>(firstValue);
         merged.addAll(secondValue);
         return merged;
      };
   }

   static <T, R> DataMapValueMerger<R, Set<T>> setMerger() {
      return (registry, first, firstValue, second, secondValue) -> {
         Set<T> merged = new HashSet<>(firstValue);
         merged.addAll(secondValue);
         return merged;
      };
   }

   static <K, V, R> DataMapValueMerger<R, Map<K, V>> mapMerger() {
      return (registry, first, firstValue, second, secondValue) -> {
         Map<K, V> merged = new HashMap<>(firstValue);
         merged.putAll(secondValue);
         return merged;
      };
   }
}
