package net.neoforged.neoforge.registries;

public class DataMapLoader implements net.minecraft.server.packs.resources.PreparableReloadListener {
   private static final org.slf4j.Logger LOGGER = null;
   public static final java.lang.String PATH = null;
   private java.util.Map<net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<?>>, net.neoforged.neoforge.registries.DataMapLoader.LoadResult<?>> results;
   private net.neoforged.neoforge.common.conditions.ICondition.IContext conditionContext;
   private net.minecraft.core.RegistryAccess registryAccess;
   public DataMapLoader(net.neoforged.neoforge.common.conditions.ICondition.IContext p0, net.minecraft.core.RegistryAccess p1) {
      this.conditionContext = p0;
      this.registryAccess = p1;
   }
   public java.util.concurrent.CompletableFuture<java.lang.Void> reload(net.minecraft.server.packs.resources.PreparableReloadListener.PreparationBarrier p0, net.minecraft.server.packs.resources.ResourceManager p1, net.minecraft.util.profiling.ProfilerFiller p2, net.minecraft.util.profiling.ProfilerFiller p3, java.util.concurrent.Executor p4, java.util.concurrent.Executor p5) {
      return null;
   }
   public void apply() {
   }
   private <T> void apply(net.neoforged.neoforge.registries.BaseMappedRegistry<T> p0, net.neoforged.neoforge.registries.DataMapLoader.LoadResult<T> p1) {
   }
   private <T, R> java.util.Map<net.minecraft.resources.ResourceKey<R>, T> buildDataMap(net.minecraft.core.Registry<R> p0, net.neoforged.neoforge.registries.datamaps.DataMapType<R, T> p1, java.util.List<net.neoforged.neoforge.registries.datamaps.DataMapFile<T, R>> p2) {
      return null;
   }
   private java.util.concurrent.CompletableFuture<java.util.Map<net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<?>>, net.neoforged.neoforge.registries.DataMapLoader.LoadResult<?>>> load(net.minecraft.server.packs.resources.ResourceManager p0, java.util.concurrent.Executor p1, net.minecraft.util.profiling.ProfilerFiller p2) {
      return null;
   }
   private static java.util.Map<net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<?>>, net.neoforged.neoforge.registries.DataMapLoader.LoadResult<?>> load(net.minecraft.server.packs.resources.ResourceManager p0, net.minecraft.util.profiling.ProfilerFiller p1, net.minecraft.core.RegistryAccess p2, net.neoforged.neoforge.common.conditions.ICondition.IContext p3) {
      return null;
   }
   public static java.lang.String getFolderLocation(net.minecraft.resources.ResourceLocation p0) {
      return null;
   }
   private static <A, T> java.util.List<net.neoforged.neoforge.registries.datamaps.DataMapFile<A, T>> readData(net.minecraft.resources.RegistryOps<com.google.gson.JsonElement> p0, net.neoforged.neoforge.registries.datamaps.DataMapType<T, A> p1, net.minecraft.resources.ResourceKey<net.minecraft.core.Registry<T>> p2, java.util.List<net.minecraft.server.packs.resources.Resource> p3) {
      return null;
   }

   final static class LoadResult<T> {
      private java.util.Map<net.neoforged.neoforge.registries.datamaps.DataMapType<T, ?>, java.util.List<net.neoforged.neoforge.registries.datamaps.DataMapFile<?, T>>> results;
      private LoadResult(java.util.Map<net.neoforged.neoforge.registries.datamaps.DataMapType<T, ?>, java.util.List<net.neoforged.neoforge.registries.datamaps.DataMapFile<?, T>>> p0) {
         this.results = p0;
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
      public java.util.Map<net.neoforged.neoforge.registries.datamaps.DataMapType<T, ?>, java.util.List<net.neoforged.neoforge.registries.datamaps.DataMapFile<?, T>>> results() {
         return null;
      }
   }
}
