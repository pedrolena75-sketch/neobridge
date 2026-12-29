/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.capabilities;

import dev.neobridge.capability.CapabilityFallbacks;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;

public final class EntityCapability<T, C> extends BaseCapability<T, C> {
   private static final Map<ResourceLocation, EntityCapability<?, ?>> REGISTRY = new ConcurrentHashMap<>();
   private final Map<EntityType<?>, List<ICapabilityProvider<Entity, C, T>>> providers = new IdentityHashMap<>();

   private EntityCapability(ResourceLocation name, Class<T> typeClass, Class<C> contextClass) {
      super(name, typeClass, contextClass);
   }

   @SuppressWarnings("unchecked")
   public static <T, C> EntityCapability<T, C> create(ResourceLocation name, Class<T> typeClass, Class<C> contextClass) {
      return (EntityCapability<T, C>)REGISTRY.computeIfAbsent(name, n -> new EntityCapability<>(n, typeClass, contextClass));
   }

   public static <T> EntityCapability<T, Direction> createSided(ResourceLocation name, Class<T> typeClass) {
      return create(name, typeClass, Direction.class);
   }

   public static <T> EntityCapability<T, Void> createVoid(ResourceLocation name, Class<T> typeClass) {
      return create(name, typeClass, Void.class);
   }

   public static synchronized List<EntityCapability<?, ?>> getAll() {
      return List.copyOf(REGISTRY.values());
   }

   synchronized void addProvider(EntityType<?> type, ICapabilityProvider<Entity, C, T> provider) {
      this.providers.computeIfAbsent(type, t -> new ArrayList<>()).add(provider);
   }

   boolean hasProvider(EntityType<?> type) {
      return this.providers.containsKey(type);
   }

   public T getCapability(Entity entity, C context) {
      List<ICapabilityProvider<Entity, C, T>> list = this.providers.get(entity.getType());
      if (list != null) {
         for (ICapabilityProvider<Entity, C, T> provider : list) {
            T result = provider.getCapability(entity, context);
            if (result != null) {
               return result;
            }
         }
      }

      return CapabilityFallbacks.entity(this, entity, context);
   }
}
