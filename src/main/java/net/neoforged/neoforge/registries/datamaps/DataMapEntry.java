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
      return "DataMapEntry[value=" + this.value + ", replace=" + this.replace + "]";
   }
   public final int hashCode() {
      return java.util.Objects.hash(this.value, this.replace);
   }
   public final boolean equals(java.lang.Object p0) {
      return p0 instanceof DataMapEntry<?> other && java.util.Objects.equals(this.value, other.value) && java.util.Objects.equals(this.replace, other.replace);
   }
   public T value() {
      return this.value;
   }
   public boolean replace() {
      return this.replace;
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
         return "Removal[key=" + this.key + ", remover=" + this.remover + "]";
      }
      public final int hashCode() {
         return java.util.Objects.hash(this.key, this.remover);
      }
      public final boolean equals(java.lang.Object p0) {
         return p0 instanceof Removal<?,?> other && java.util.Objects.equals(this.key, other.key) && java.util.Objects.equals(this.remover, other.remover);
      }
      public com.mojang.datafixers.util.Either<net.minecraft.tags.TagKey<R>, net.minecraft.resources.ResourceKey<R>> key() {
         return this.key;
      }
      public java.util.Optional<net.neoforged.neoforge.registries.datamaps.DataMapValueRemover<R, T>> remover() {
         return this.remover;
      }
   }
}
