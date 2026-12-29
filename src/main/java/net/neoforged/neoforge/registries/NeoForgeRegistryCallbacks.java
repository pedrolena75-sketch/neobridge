/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.registries;

class NeoForgeRegistryCallbacks {
   NeoForgeRegistryCallbacks() {
   }

   static class AttributeCallbacks implements net.neoforged.neoforge.registries.callback.BakeCallback<net.minecraft.world.entity.ai.attributes.Attribute> {
      static final net.neoforged.neoforge.registries.NeoForgeRegistryCallbacks.AttributeCallbacks INSTANCE = null;
      AttributeCallbacks() {
      }
      public void onBake(net.minecraft.core.Registry<net.minecraft.world.entity.ai.attributes.Attribute> p0) {
      }
   }

   static class BlockCallbacks implements net.neoforged.neoforge.registries.callback.AddCallback<net.minecraft.world.level.block.Block>, net.neoforged.neoforge.registries.callback.ClearCallback<net.minecraft.world.level.block.Block>, net.neoforged.neoforge.registries.callback.BakeCallback<net.minecraft.world.level.block.Block> {
      static final net.neoforged.neoforge.registries.NeoForgeRegistryCallbacks.BlockCallbacks INSTANCE = null;
      static final net.neoforged.neoforge.registries.NeoForgeRegistryCallbacks.BlockCallbacks.ClearableObjectIntIdentityMap<net.minecraft.world.level.block.state.BlockState> BLOCKSTATE_TO_ID_MAP = null;
      private java.util.Set<net.minecraft.world.level.block.Block> addedBlocks;
      BlockCallbacks() {
         this.addedBlocks = null;
      }
      public void onAdd(net.minecraft.core.Registry<net.minecraft.world.level.block.Block> p0, int p1, net.minecraft.resources.ResourceKey<net.minecraft.world.level.block.Block> p2, net.minecraft.world.level.block.Block p3) {
      }
      public void onClear(net.minecraft.core.Registry<net.minecraft.world.level.block.Block> p0, boolean p1) {
      }
      public void onBake(net.minecraft.core.Registry<net.minecraft.world.level.block.Block> p0) {
      }

      static class ClearableObjectIntIdentityMap<T> extends net.minecraft.core.IdMapper<T> {
         private ClearableObjectIntIdentityMap() {
         }
         void clear() {
         }
      }
   }

   static class ItemCallbacks implements net.neoforged.neoforge.registries.callback.AddCallback<net.minecraft.world.item.Item>, net.neoforged.neoforge.registries.callback.ClearCallback<net.minecraft.world.item.Item> {
      static final net.neoforged.neoforge.registries.NeoForgeRegistryCallbacks.ItemCallbacks INSTANCE = null;
      static final java.util.Map<net.minecraft.world.level.block.Block, net.minecraft.world.item.Item> BLOCK_TO_ITEM_MAP = null;
      ItemCallbacks() {
      }
      public void onAdd(net.minecraft.core.Registry<net.minecraft.world.item.Item> p0, int p1, net.minecraft.resources.ResourceKey<net.minecraft.world.item.Item> p2, net.minecraft.world.item.Item p3) {
      }
      public void onClear(net.minecraft.core.Registry<net.minecraft.world.item.Item> p0, boolean p1) {
      }
   }

   static class PoiTypeCallbacks implements net.neoforged.neoforge.registries.callback.AddCallback<net.minecraft.world.entity.ai.village.poi.PoiType>, net.neoforged.neoforge.registries.callback.ClearCallback<net.minecraft.world.entity.ai.village.poi.PoiType> {
      static final net.neoforged.neoforge.registries.NeoForgeRegistryCallbacks.PoiTypeCallbacks INSTANCE = null;
      static final java.util.Map<net.minecraft.world.level.block.state.BlockState, net.minecraft.core.Holder<net.minecraft.world.entity.ai.village.poi.PoiType>> BLOCKSTATE_TO_POI_TYPE_MAP = null;
      PoiTypeCallbacks() {
      }
      public void onAdd(net.minecraft.core.Registry<net.minecraft.world.entity.ai.village.poi.PoiType> p0, int p1, net.minecraft.resources.ResourceKey<net.minecraft.world.entity.ai.village.poi.PoiType> p2, net.minecraft.world.entity.ai.village.poi.PoiType p3) {
      }
      public void onClear(net.minecraft.core.Registry<net.minecraft.world.entity.ai.village.poi.PoiType> p0, boolean p1) {
      }
   }
}
