package net.neoforged.neoforge.registries.datamaps;

public interface DataMapValueMerger<R, T> {
   public abstract T merge(net.minecraft.core.Registry<R> p0, com.mojang.datafixers.util.Either<net.minecraft.tags.TagKey<R>, net.minecraft.resources.ResourceKey<R>> p1, T p2, com.mojang.datafixers.util.Either<net.minecraft.tags.TagKey<R>, net.minecraft.resources.ResourceKey<R>> p3, T p4);
   public static <T, R> net.neoforged.neoforge.registries.datamaps.DataMapValueMerger<R, T> defaultMerger() {
      return (net.neoforged.neoforge.registries.datamaps.DataMapValueMerger<R, T>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.registries.datamaps.DataMapValueMerger.class, null, DataMapValueMerger.class, "net/neoforged/neoforge/registries/datamaps/DataMapValueMerger", "defaultMerger");
   }
   public static <T, R> net.neoforged.neoforge.registries.datamaps.DataMapValueMerger<R, java.util.List<T>> listMerger() {
      return (net.neoforged.neoforge.registries.datamaps.DataMapValueMerger<R, java.util.List<T>>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.registries.datamaps.DataMapValueMerger.class, null, DataMapValueMerger.class, "net/neoforged/neoforge/registries/datamaps/DataMapValueMerger", "listMerger");
   }
   public static <T, R> net.neoforged.neoforge.registries.datamaps.DataMapValueMerger<R, java.util.Set<T>> setMerger() {
      return (net.neoforged.neoforge.registries.datamaps.DataMapValueMerger<R, java.util.Set<T>>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.registries.datamaps.DataMapValueMerger.class, null, DataMapValueMerger.class, "net/neoforged/neoforge/registries/datamaps/DataMapValueMerger", "setMerger");
   }
   public static <K, V, R> net.neoforged.neoforge.registries.datamaps.DataMapValueMerger<R, java.util.Map<K, V>> mapMerger() {
      return (net.neoforged.neoforge.registries.datamaps.DataMapValueMerger<R, java.util.Map<K, V>>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.registries.datamaps.DataMapValueMerger.class, null, DataMapValueMerger.class, "net/neoforged/neoforge/registries/datamaps/DataMapValueMerger", "mapMerger");
   }
}
