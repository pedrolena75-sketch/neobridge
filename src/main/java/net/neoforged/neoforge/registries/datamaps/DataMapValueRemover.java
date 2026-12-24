package net.neoforged.neoforge.registries.datamaps;

public interface DataMapValueRemover<R, T> {
   public abstract java.util.Optional<T> remove(T p0, net.minecraft.core.Registry<R> p1, com.mojang.datafixers.util.Either<net.minecraft.tags.TagKey<R>, net.minecraft.resources.ResourceKey<R>> p2, R p3);

   public static class Default<T, R> implements net.neoforged.neoforge.registries.datamaps.DataMapValueRemover<R, T> {
      public static final net.neoforged.neoforge.registries.datamaps.DataMapValueRemover.Default<?, ?> INSTANCE = null;
      private Default() {
      }
      public static <T, R> net.neoforged.neoforge.registries.datamaps.DataMapValueRemover.Default<T, R> defaultRemover() {
         return (net.neoforged.neoforge.registries.datamaps.DataMapValueRemover.Default<T, R>)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.registries.datamaps.DataMapValueRemover.Default.class, null, DataMapValueRemover.Default.class, "net/neoforged/neoforge/registries/datamaps/DataMapValueRemover$Default", "defaultRemover");
      }
      public static <T, R> com.mojang.serialization.Codec<net.neoforged.neoforge.registries.datamaps.DataMapValueRemover.Default<T, R>> codec() {
         return (com.mojang.serialization.Codec<net.neoforged.neoforge.registries.datamaps.DataMapValueRemover.Default<T, R>>)dev.neobridge.runtime.LateLink.stub(com.mojang.serialization.Codec.class, null, DataMapValueRemover.Default.class, "net/neoforged/neoforge/registries/datamaps/DataMapValueRemover$Default", "codec");
      }
      public java.util.Optional<T> remove(T p0, net.minecraft.core.Registry<R> p1, com.mojang.datafixers.util.Either<net.minecraft.tags.TagKey<R>, net.minecraft.resources.ResourceKey<R>> p2, R p3) {
         return (java.util.Optional<T>)dev.neobridge.runtime.LateLink.stub(java.util.Optional.class, this, DataMapValueRemover.Default.class, "net/neoforged/neoforge/registries/datamaps/DataMapValueRemover$Default", "remove");
      }
   }
}
