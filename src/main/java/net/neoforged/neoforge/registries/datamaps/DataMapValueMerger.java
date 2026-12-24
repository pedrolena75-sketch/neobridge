package net.neoforged.neoforge.registries.datamaps;

public interface DataMapValueMerger<R, T> {
   public abstract T merge(net.minecraft.core.Registry<R> p0, com.mojang.datafixers.util.Either<net.minecraft.tags.TagKey<R>, net.minecraft.resources.ResourceKey<R>> p1, T p2, com.mojang.datafixers.util.Either<net.minecraft.tags.TagKey<R>, net.minecraft.resources.ResourceKey<R>> p3, T p4);
   public static <T, R> net.neoforged.neoforge.registries.datamaps.DataMapValueMerger<R, T> defaultMerger() {
      return null;
   }
   public static <T, R> net.neoforged.neoforge.registries.datamaps.DataMapValueMerger<R, java.util.List<T>> listMerger() {
      return null;
   }
   public static <T, R> net.neoforged.neoforge.registries.datamaps.DataMapValueMerger<R, java.util.Set<T>> setMerger() {
      return null;
   }
   public static <K, V, R> net.neoforged.neoforge.registries.datamaps.DataMapValueMerger<R, java.util.Map<K, V>> mapMerger() {
      return null;
   }
}
