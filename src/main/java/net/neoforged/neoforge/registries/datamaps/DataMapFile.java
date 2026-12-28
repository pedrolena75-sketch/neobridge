package net.neoforged.neoforge.registries.datamaps;

public final class DataMapFile<T, R> {
   private boolean replace;
   private java.util.Map<com.mojang.datafixers.util.Either<net.minecraft.tags.TagKey<R>, net.minecraft.resources.ResourceKey<R>>, java.util.Optional<net.neoforged.neoforge.common.conditions.WithConditions<net.neoforged.neoforge.registries.datamaps.DataMapEntry<T>>>> values;
   private java.util.List<net.neoforged.neoforge.registries.datamaps.DataMapEntry.Removal<T, R>> removals;
   public DataMapFile(boolean p0, java.util.Map<com.mojang.datafixers.util.Either<net.minecraft.tags.TagKey<R>, net.minecraft.resources.ResourceKey<R>>, java.util.Optional<net.neoforged.neoforge.common.conditions.WithConditions<net.neoforged.neoforge.registries.datamaps.DataMapEntry<T>>>> p1, java.util.List<net.neoforged.neoforge.registries.datamaps.DataMapEntry.Removal<T, R>> p2) {
      this.replace = p0;
      this.values = p1;
      this.removals = p2;
   }
   public static <T, R> com.mojang.serialization.Codec<net.neoforged.neoforge.registries.datamaps.DataMapFile<T, R>> codec(net.minecraft.resources.ResourceKey<net.minecraft.core.Registry<R>> p0, net.neoforged.neoforge.registries.datamaps.DataMapType<R, T> p1) {
      return (com.mojang.serialization.Codec<net.neoforged.neoforge.registries.datamaps.DataMapFile<T, R>>)dev.neobridge.runtime.LateLink.stub(com.mojang.serialization.Codec.class, null, DataMapFile.class, "net/neoforged/neoforge/registries/datamaps/DataMapFile", "codec");
   }
   public final java.lang.String toString() {
      return "DataMapFile[replace=" + this.replace + ", values=" + this.values + ", removals=" + this.removals + "]";
   }
   public final int hashCode() {
      return java.util.Objects.hash(this.replace, this.values, this.removals);
   }
   public final boolean equals(java.lang.Object p0) {
      return p0 instanceof DataMapFile<?,?> other && java.util.Objects.equals(this.replace, other.replace) && java.util.Objects.equals(this.values, other.values) && java.util.Objects.equals(this.removals, other.removals);
   }
   public boolean replace() {
      return this.replace;
   }
   public java.util.List<net.neoforged.neoforge.registries.datamaps.DataMapEntry.Removal<T, R>> removals() {
      return this.removals;
   }
}
