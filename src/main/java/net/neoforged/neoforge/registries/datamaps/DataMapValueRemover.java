package net.neoforged.neoforge.registries.datamaps;

public interface DataMapValueRemover<R, T> {
   public abstract java.util.Optional<T> remove(T p0, net.minecraft.core.Registry<R> p1, com.mojang.datafixers.util.Either<net.minecraft.tags.TagKey<R>, net.minecraft.resources.ResourceKey<R>> p2, R p3);

   public static class Default<T, R> implements net.neoforged.neoforge.registries.datamaps.DataMapValueRemover<R, T> {
      public static final net.neoforged.neoforge.registries.datamaps.DataMapValueRemover.Default<?, ?> INSTANCE = null;
      private Default() {
      }
      public static <T, R> net.neoforged.neoforge.registries.datamaps.DataMapValueRemover.Default<T, R> defaultRemover() {
         return null;
      }
      public static <T, R> com.mojang.serialization.Codec<net.neoforged.neoforge.registries.datamaps.DataMapValueRemover.Default<T, R>> codec() {
         return null;
      }
      public java.util.Optional<T> remove(T p0, net.minecraft.core.Registry<R> p1, com.mojang.datafixers.util.Either<net.minecraft.tags.TagKey<R>, net.minecraft.resources.ResourceKey<R>> p2, R p3) {
         return null;
      }
   }
}
