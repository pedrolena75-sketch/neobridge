/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.registries;

public abstract class BaseMappedRegistry<T> implements net.minecraft.core.Registry<T> {
   protected java.util.List<net.neoforged.neoforge.registries.callback.AddCallback<T>> addCallbacks;
   protected java.util.List<net.neoforged.neoforge.registries.callback.BakeCallback<T>> bakeCallbacks;
   protected java.util.List<net.neoforged.neoforge.registries.callback.ClearCallback<T>> clearCallbacks;
   java.util.Map<net.minecraft.resources.ResourceLocation, net.minecraft.resources.ResourceLocation> aliases;
   java.util.Map<net.neoforged.neoforge.registries.datamaps.DataMapType<T, ?>, java.util.Map<net.minecraft.resources.ResourceKey<T>, ?>> dataMaps;
   private int maxId;
   private boolean sync;
   public BaseMappedRegistry() {
      this.addCallbacks = null;
      this.bakeCallbacks = null;
      this.clearCallbacks = null;
      this.aliases = null;
      this.dataMaps = null;
   }
   void setSync(boolean p0) {
      this.sync = p0;
   }
   public boolean doesSync() {
      return false;
   }
   void setMaxId(int p0) {
      this.maxId = p0;
   }
   public int getMaxId() {
      return this.maxId;
   }
   public void addCallback(net.neoforged.neoforge.registries.callback.RegistryCallback<T> p0) {
   }
   public void addAlias(net.minecraft.resources.ResourceLocation p0, net.minecraft.resources.ResourceLocation p1) {
   }
   public net.minecraft.resources.ResourceLocation resolve(net.minecraft.resources.ResourceLocation p0) {
      return (net.minecraft.resources.ResourceLocation)dev.neobridge.runtime.LateLink.stub(net.minecraft.resources.ResourceLocation.class, this, BaseMappedRegistry.class, "net/neoforged/neoforge/registries/BaseMappedRegistry", "resolve");
   }
   public net.minecraft.resources.ResourceKey<T> resolve(net.minecraft.resources.ResourceKey<T> p0) {
      return (net.minecraft.resources.ResourceKey<T>)dev.neobridge.runtime.LateLink.stub(net.minecraft.resources.ResourceKey.class, this, BaseMappedRegistry.class, "net/neoforged/neoforge/registries/BaseMappedRegistry", "resolve");
   }
   public int getId(net.minecraft.resources.ResourceKey<T> p0) {
      return 0;
   }
   public int getId(net.minecraft.resources.ResourceLocation p0) {
      return 0;
   }
   protected void clear(boolean p0) {
   }
   protected abstract void registerIdMapping(net.minecraft.resources.ResourceKey<T> p0, int p1);
   protected abstract void unfreeze();
   public <A> A getData(net.neoforged.neoforge.registries.datamaps.DataMapType<T, A> p0, net.minecraft.resources.ResourceKey<T> p1) {
      return (A)dev.neobridge.runtime.LateLink.stub(Object.class, this, BaseMappedRegistry.class, "net/neoforged/neoforge/registries/BaseMappedRegistry", "getData");
   }
   public <A> java.util.Map<net.minecraft.resources.ResourceKey<T>, A> getDataMap(net.neoforged.neoforge.registries.datamaps.DataMapType<T, A> p0) {
      return (java.util.Map<net.minecraft.resources.ResourceKey<T>, A>)dev.neobridge.runtime.LateLink.stub(java.util.Map.class, this, BaseMappedRegistry.class, "net/neoforged/neoforge/registries/BaseMappedRegistry", "getDataMap");
   }

    protected abstract void unfreeze(boolean clearTags);
}
