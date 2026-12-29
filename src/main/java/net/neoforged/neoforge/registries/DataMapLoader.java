/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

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
      return (java.util.concurrent.CompletableFuture<java.lang.Void>)dev.neobridge.runtime.LateLink.stub(java.util.concurrent.CompletableFuture.class, this, DataMapLoader.class, "net/neoforged/neoforge/registries/DataMapLoader", "reload");
   }
   public void apply() {
   }
   private <T> void apply(net.neoforged.neoforge.registries.BaseMappedRegistry<T> p0, net.neoforged.neoforge.registries.DataMapLoader.LoadResult<T> p1) {
   }
   private <T, R> java.util.Map<net.minecraft.resources.ResourceKey<R>, T> buildDataMap(net.minecraft.core.Registry<R> p0, net.neoforged.neoforge.registries.datamaps.DataMapType<R, T> p1, java.util.List<net.neoforged.neoforge.registries.datamaps.DataMapFile<T, R>> p2) {
      return (java.util.Map<net.minecraft.resources.ResourceKey<R>, T>)dev.neobridge.runtime.LateLink.stub(java.util.Map.class, this, DataMapLoader.class, "net/neoforged/neoforge/registries/DataMapLoader", "buildDataMap");
   }
   private java.util.concurrent.CompletableFuture<java.util.Map<net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<?>>, net.neoforged.neoforge.registries.DataMapLoader.LoadResult<?>>> load(net.minecraft.server.packs.resources.ResourceManager p0, java.util.concurrent.Executor p1, net.minecraft.util.profiling.ProfilerFiller p2) {
      return (java.util.concurrent.CompletableFuture<java.util.Map<net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<?>>, net.neoforged.neoforge.registries.DataMapLoader.LoadResult<?>>>)dev.neobridge.runtime.LateLink.stub(java.util.concurrent.CompletableFuture.class, this, DataMapLoader.class, "net/neoforged/neoforge/registries/DataMapLoader", "load");
   }
   private static java.util.Map<net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<?>>, net.neoforged.neoforge.registries.DataMapLoader.LoadResult<?>> load(net.minecraft.server.packs.resources.ResourceManager p0, net.minecraft.util.profiling.ProfilerFiller p1, net.minecraft.core.RegistryAccess p2, net.neoforged.neoforge.common.conditions.ICondition.IContext p3) {
      return (java.util.Map<net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<?>>, net.neoforged.neoforge.registries.DataMapLoader.LoadResult<?>>)dev.neobridge.runtime.LateLink.stub(java.util.Map.class, null, DataMapLoader.class, "net/neoforged/neoforge/registries/DataMapLoader", "load");
   }
   public static java.lang.String getFolderLocation(net.minecraft.resources.ResourceLocation p0) {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, null, DataMapLoader.class, "net/neoforged/neoforge/registries/DataMapLoader", "getFolderLocation");
   }
   private static <A, T> java.util.List<net.neoforged.neoforge.registries.datamaps.DataMapFile<A, T>> readData(net.minecraft.resources.RegistryOps<com.google.gson.JsonElement> p0, net.neoforged.neoforge.registries.datamaps.DataMapType<T, A> p1, net.minecraft.resources.ResourceKey<net.minecraft.core.Registry<T>> p2, java.util.List<net.minecraft.server.packs.resources.Resource> p3) {
      return (java.util.List<net.neoforged.neoforge.registries.datamaps.DataMapFile<A, T>>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, null, DataMapLoader.class, "net/neoforged/neoforge/registries/DataMapLoader", "readData");
   }

   final static class LoadResult<T> {
      private java.util.Map<net.neoforged.neoforge.registries.datamaps.DataMapType<T, ?>, java.util.List<net.neoforged.neoforge.registries.datamaps.DataMapFile<?, T>>> results;
      private LoadResult(java.util.Map<net.neoforged.neoforge.registries.datamaps.DataMapType<T, ?>, java.util.List<net.neoforged.neoforge.registries.datamaps.DataMapFile<?, T>>> p0) {
         this.results = p0;
      }
      public final java.lang.String toString() {
         return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, DataMapLoader.LoadResult.class, "net/neoforged/neoforge/registries/DataMapLoader$LoadResult", "toString");
      }
      public final int hashCode() {
         return java.util.Objects.hash(this.results);
      }
      public final boolean equals(java.lang.Object p0) {
         return p0 instanceof LoadResult<?> other && java.util.Objects.equals(this.results, other.results);
      }
      public java.util.Map<net.neoforged.neoforge.registries.datamaps.DataMapType<T, ?>, java.util.List<net.neoforged.neoforge.registries.datamaps.DataMapFile<?, T>>> results() {
         return (java.util.Map<net.neoforged.neoforge.registries.datamaps.DataMapType<T, ?>, java.util.List<net.neoforged.neoforge.registries.datamaps.DataMapFile<?, T>>>)dev.neobridge.runtime.LateLink.stub(java.util.Map.class, this, DataMapLoader.LoadResult.class, "net/neoforged/neoforge/registries/DataMapLoader$LoadResult", "results");
      }
   }
   
   // Gerado para o 1.21.4: o DataMapLoader so declarava a forma publica e este
   // metodo abstrato do supertipo ficou por implementar.
   public java.util.concurrent.CompletableFuture<Void> reload(net.minecraft.server.packs.resources.PreparableReloadListener.PreparationBarrier barrier, net.minecraft.server.packs.resources.ResourceManager manager, java.util.concurrent.Executor fundo, java.util.concurrent.Executor jogo) {
      return barrier.wait(net.minecraft.util.Unit.INSTANCE).thenRun(() -> {});
   }
}
