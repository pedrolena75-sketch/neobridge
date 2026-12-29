/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.capabilities;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

public final class ItemCapability<T, C> extends BaseCapability<T, C> {
   private static final Map<ResourceLocation, ItemCapability<?, ?>> REGISTRY = new ConcurrentHashMap<>();
   private final Map<Item, List<ICapabilityProvider<ItemStack, C, T>>> providers = new IdentityHashMap<>();

   private ItemCapability(ResourceLocation name, Class<T> typeClass, Class<C> contextClass) {
      super(name, typeClass, contextClass);
   }

   @SuppressWarnings("unchecked")
   public static <T, C> ItemCapability<T, C> create(ResourceLocation name, Class<T> typeClass, Class<C> contextClass) {
      return (ItemCapability<T, C>)REGISTRY.computeIfAbsent(name, n -> new ItemCapability<>(n, typeClass, contextClass));
   }

   public static <T> ItemCapability<T, Void> createVoid(ResourceLocation name, Class<T> typeClass) {
      return create(name, typeClass, Void.class);
   }

   public static synchronized List<ItemCapability<?, ?>> getAll() {
      return List.copyOf(REGISTRY.values());
   }

   synchronized void addProvider(Item item, ICapabilityProvider<ItemStack, C, T> provider) {
      this.providers.computeIfAbsent(item, i -> new ArrayList<>()).add(provider);
   }

   boolean hasProvider(Item item) {
      return this.providers.containsKey(item);
   }

   public synchronized java.util.Set<Item> neobridge$items() {
      return java.util.Set.copyOf(this.providers.keySet());
   }

   public T getCapability(ItemStack stack, C context) {
      if (stack.isEmpty()) {
         return null;
      }

      List<ICapabilityProvider<ItemStack, C, T>> list = this.providers.get(stack.getItem());
      if (list != null) {
         for (ICapabilityProvider<ItemStack, C, T> provider : list) {
            T result = provider.getCapability(stack, context);
            if (result != null) {
               return result;
            }
         }
      }

      // sem provider NeoForge: itens que a Fabric API conhece (baldes vanilla, tanques de mods Fabric)
      return dev.neobridge.capability.CapabilityFallbacks.item(this, stack, context);
   }
}
