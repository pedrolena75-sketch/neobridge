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
      return (com.mojang.serialization.Codec<net.neoforged.neoforge.registries.datamaps.DataMapEntry<T>>)dev.neobridge.runtime.LateLink.stub(com.mojang.serialization.Codec.class, null, DataMapEntry.class, "net/neoforged/neoforge/registries/datamaps/DataMapEntry", "codec");
   }
   public final java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, DataMapEntry.class, "net/neoforged/neoforge/registries/datamaps/DataMapEntry", "toString");
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public T value() {
      return (T)dev.neobridge.runtime.LateLink.stub(Object.class, this, DataMapEntry.class, "net/neoforged/neoforge/registries/datamaps/DataMapEntry", "value");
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
         return (com.mojang.serialization.Codec<net.neoforged.neoforge.registries.datamaps.DataMapEntry.Removal<T, R>>)dev.neobridge.runtime.LateLink.stub(com.mojang.serialization.Codec.class, null, DataMapEntry.Removal.class, "net/neoforged/neoforge/registries/datamaps/DataMapEntry$Removal", "codec");
      }
      public final java.lang.String toString() {
         return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, DataMapEntry.Removal.class, "net/neoforged/neoforge/registries/datamaps/DataMapEntry$Removal", "toString");
      }
      public final int hashCode() {
         return 0;
      }
      public final boolean equals(java.lang.Object p0) {
         return false;
      }
      public com.mojang.datafixers.util.Either<net.minecraft.tags.TagKey<R>, net.minecraft.resources.ResourceKey<R>> key() {
         return (com.mojang.datafixers.util.Either<net.minecraft.tags.TagKey<R>, net.minecraft.resources.ResourceKey<R>>)dev.neobridge.runtime.LateLink.stub(com.mojang.datafixers.util.Either.class, this, DataMapEntry.Removal.class, "net/neoforged/neoforge/registries/datamaps/DataMapEntry$Removal", "key");
      }
      public java.util.Optional<net.neoforged.neoforge.registries.datamaps.DataMapValueRemover<R, T>> remover() {
         return (java.util.Optional<net.neoforged.neoforge.registries.datamaps.DataMapValueRemover<R, T>>)dev.neobridge.runtime.LateLink.stub(java.util.Optional.class, this, DataMapEntry.Removal.class, "net/neoforged/neoforge/registries/datamaps/DataMapEntry$Removal", "remover");
      }
   }
}
