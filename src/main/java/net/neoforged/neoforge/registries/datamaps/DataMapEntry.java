package net.neoforged.neoforge.registries.datamaps;

public final class DataMapEntry<T> {
   private T value;
   private boolean replace;
   private DataMapEntry(T p0) {
      this.value = p0;
      this.replace = false;
   }
   public DataMapEntry(T p0, boolean p1) {
      this.value = p0;
      this.replace = p1;
   }
   public static <T> com.mojang.serialization.Codec<net.neoforged.neoforge.registries.datamaps.DataMapEntry<T>> codec(net.neoforged.neoforge.registries.datamaps.DataMapType<?, T> p0) {
      return null;
   }
   public final java.lang.String toString() {
      return null;
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public T value() {
      return null;
   }
   public boolean replace() {
      return false;
   }

   public final static class Removal<T, R> {
      private com.mojang.datafixers.util.Either<net.minecraft.tags.TagKey<R>, net.minecraft.resources.ResourceKey<R>> key;
      private java.util.Optional<net.neoforged.neoforge.registries.datamaps.DataMapValueRemover<R, T>> remover;
      private Removal(com.mojang.datafixers.util.Either<net.minecraft.tags.TagKey<R>, net.minecraft.resources.ResourceKey<R>> p0) {
         this.key = p0;
         this.remover = null;
      }
      public Removal(com.mojang.datafixers.util.Either<net.minecraft.tags.TagKey<R>, net.minecraft.resources.ResourceKey<R>> p0, java.util.Optional<net.neoforged.neoforge.registries.datamaps.DataMapValueRemover<R, T>> p1) {
         this.key = p0;
         this.remover = p1;
      }
      public static <T, R> com.mojang.serialization.Codec<net.neoforged.neoforge.registries.datamaps.DataMapEntry.Removal<T, R>> codec(com.mojang.serialization.Codec<com.mojang.datafixers.util.Either<net.minecraft.tags.TagKey<R>, net.minecraft.resources.ResourceKey<R>>> p0, net.neoforged.neoforge.registries.datamaps.DataMapType<R, T> p1) {
         return null;
      }
      public final java.lang.String toString() {
         return null;
      }
      public final int hashCode() {
         return 0;
      }
      public final boolean equals(java.lang.Object p0) {
         return false;
      }
      public com.mojang.datafixers.util.Either<net.minecraft.tags.TagKey<R>, net.minecraft.resources.ResourceKey<R>> key() {
         return null;
      }
      public java.util.Optional<net.neoforged.neoforge.registries.datamaps.DataMapValueRemover<R, T>> remover() {
         return null;
      }
   }
}
