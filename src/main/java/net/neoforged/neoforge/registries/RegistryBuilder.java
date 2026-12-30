/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.registries;

import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.fabricmc.fabric.api.event.registry.RegistryAttribute;
import net.fabricmc.fabric.api.event.registry.RegistryEntryAddedCallback;
import com.mojang.serialization.Lifecycle;
import net.minecraft.core.DefaultedMappedRegistry;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.registries.callback.AddCallback;
import net.neoforged.neoforge.registries.callback.BakeCallback;
import net.neoforged.neoforge.registries.callback.ClearCallback;
import net.neoforged.neoforge.registries.callback.RegistryCallback;

/** Registros novos de mods NeoForge viram registros do Fabric (FabricRegistryBuilder), sincronizados quando pedido. */
public class RegistryBuilder<T> {
   private static final List<Runnable> BAKE_CALLBACKS = new ArrayList<>();
   private ResourceKey<? extends Registry<T>> registryKey;
   private final List<RegistryCallback<T>> callbacks = new ArrayList<>();
   private ResourceLocation defaultKey;
   private boolean sync;
   private boolean intrusive;

   public RegistryBuilder(ResourceKey<? extends Registry<T>> registryKey) {
      this.registryKey = registryKey;
   }

   // ---- do Forge. Os numeros, a gravacao e o que substitui o que ja la esta ficam com o Fabric: nao tem efeito aqui ----

   public RegistryBuilder() {
      this.sync = true;
   }

   public static <T> RegistryBuilder<T> of() {
      return new RegistryBuilder<>();
   }

   public static <T> RegistryBuilder<T> of(String name) {
      return of(ResourceLocation.parse(name));
   }

   public static <T> RegistryBuilder<T> of(ResourceLocation name) {
      return new RegistryBuilder<T>().setName(name);
   }

   public RegistryBuilder<T> setName(ResourceLocation name) {
      this.registryKey = ResourceKey.createRegistryKey(name);
      return this;
   }

   void neobridge$nameIfMissing(ResourceLocation name) {
      if (this.registryKey == null) {
         this.setName(name);
      }
   }

   public RegistryBuilder<T> setDefaultKey(ResourceLocation key) {
      return this.defaultKey(key);
   }

   public RegistryBuilder<T> setIDRange(int min, int max) {
      return this;
   }

   public RegistryBuilder<T> setMaxID(int max) {
      return this;
   }

   public RegistryBuilder<T> disableSaving() {
      return this;
   }

   public RegistryBuilder<T> disableSync() {
      return this.sync(false);
   }

   public RegistryBuilder<T> disableOverrides() {
      return this;
   }

   public RegistryBuilder<T> allowModification() {
      return this;
   }

   public RegistryBuilder<T> legacyName(String name) {
      return this;
   }

   public RegistryBuilder<T> legacyName(ResourceLocation name) {
      return this;
   }

   public RegistryBuilder<T> hasTags() {
      return this;
   }

   public ResourceLocation getDefault() {
      return this.defaultKey;
   }

   public boolean getSync() {
      return this.sync;
   }

   public RegistryBuilder<T> defaultKey(ResourceLocation key) {
      this.defaultKey = key;
      return this;
   }

   public RegistryBuilder<T> defaultKey(ResourceKey<T> key) {
      return this.defaultKey(key.location());
   }

   public RegistryBuilder<T> callback(RegistryCallback<T> callback) {
      this.callbacks.add(callback);
      return this;
   }

   public RegistryBuilder<T> onAdd(AddCallback<T> callback) {
      return this.callback(callback);
   }

   public RegistryBuilder<T> onBake(BakeCallback<T> callback) {
      return this.callback(callback);
   }

   public RegistryBuilder<T> onClear(ClearCallback<T> callback) {
      return this.callback(callback);
   }

   public RegistryBuilder<T> maxId(int maxId) {
      return this;
   }

   public RegistryBuilder<T> disableRegistrationCheck() {
      return this;
   }

   public RegistryBuilder<T> sync(boolean sync) {
      this.sync = sync;
      return this;
   }

   public RegistryBuilder<T> withIntrusiveHolders() {
      this.intrusive = true;
      return this;
   }

   @SuppressWarnings("unchecked")
   public Registry<T> create() {
      Registry<?> existing = BuiltInRegistries.REGISTRY.getValue(this.registryKey.location());
      if (existing != null) {
         return (Registry<T>)existing;
      }

      ResourceKey<Registry<T>> key = (ResourceKey<Registry<T>>)this.registryKey;
      FabricRegistryBuilder<T, ? extends MappedRegistry<T>> builder;
      if (this.intrusive) {
         // ex.: Create (MountedItemStorageType) pede holders intrusivos no construtor dos objetos
         MappedRegistry<T> registry = this.defaultKey != null
            ? new DefaultedMappedRegistry<>(this.defaultKey.toString(), key, Lifecycle.stable(), true)
            : new MappedRegistry<>(key, Lifecycle.stable(), true);
         builder = FabricRegistryBuilder.from(registry);
      } else {
         builder = this.defaultKey != null ? FabricRegistryBuilder.createDefaulted(key, this.defaultKey) : FabricRegistryBuilder.createSimple(key);
      }
      if (this.sync) {
         builder.attribute(RegistryAttribute.SYNCED);
      }

      Registry<T> registry = builder.buildAndRegister();
      for (RegistryCallback<T> cb : this.callbacks) {
         neobridge$addCallback(registry, cb);
      }

      return registry;
   }

   /** IRegistryExtension.addCallback: o JarPatcher redireciona Registry.addCallback para aqui. */
   @SuppressWarnings("unchecked")
   public static <T> void neobridge$addCallback(Registry<T> registry, RegistryCallback<T> cb) {
      ResourceKey<? extends Registry<T>> key = registry.key();
      if (cb instanceof AddCallback<T> add) {
         RegistryEntryAddedCallback.event(registry)
            .register((rawId, id, object) -> add.onAdd(registry, rawId, ResourceKey.create((ResourceKey<Registry<T>>)key, id), object));
      }

      if (cb instanceof BakeCallback<T> bake) {
         synchronized (BAKE_CALLBACKS) {
            BAKE_CALLBACKS.add(() -> bake.onBake(registry));
         }
      }
   }

   public static <T, C extends RegistryCallback<T>> void neobridge$addCallback(Registry<T> registry, Class<C> type, C cb) {
      neobridge$addCallback(registry, cb);
   }

   /** Chamado pelo NeoBridge depois de todos os RegisterEvent. */
   public static void neobridge$bakeAll() {
      synchronized (BAKE_CALLBACKS) {
         BAKE_CALLBACKS.forEach(Runnable::run);
      }
   }
}
