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
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, DataMapFile.class, "net/neoforged/neoforge/registries/datamaps/DataMapFile", "toString");
   }
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public boolean replace() {
      return false;
   }
   public java.util.List<net.neoforged.neoforge.registries.datamaps.DataMapEntry.Removal<T, R>> removals() {
      return (java.util.List<net.neoforged.neoforge.registries.datamaps.DataMapEntry.Removal<T, R>>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, this, DataMapFile.class, "net/neoforged/neoforge/registries/datamaps/DataMapFile", "removals");
   }
}
