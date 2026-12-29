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
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class BlockCapability<T, C> extends BaseCapability<T, C> {
   private static final Map<ResourceLocation, BlockCapability<?, ?>> REGISTRY = new ConcurrentHashMap<>();
   private final Map<Block, List<IBlockCapabilityProvider<T, C>>> providers = new IdentityHashMap<>();

   private BlockCapability(ResourceLocation name, Class<T> typeClass, Class<C> contextClass) {
      super(name, typeClass, contextClass);
   }

   @SuppressWarnings("unchecked")
   public static <T, C> BlockCapability<T, C> create(ResourceLocation name, Class<T> typeClass, Class<C> contextClass) {
      return (BlockCapability<T, C>)REGISTRY.computeIfAbsent(name, n -> new BlockCapability<>(n, typeClass, contextClass));
   }

   public static <T> BlockCapability<T, Direction> createSided(ResourceLocation name, Class<T> typeClass) {
      return create(name, typeClass, Direction.class);
   }

   public static <T> BlockCapability<T, Void> createVoid(ResourceLocation name, Class<T> typeClass) {
      return create(name, typeClass, Void.class);
   }

   public static synchronized List<BlockCapability<?, ?>> getAll() {
      return List.copyOf(REGISTRY.values());
   }

   synchronized void addProvider(IBlockCapabilityProvider<T, C> provider, Block block) {
      this.providers.computeIfAbsent(block, b -> new ArrayList<>()).add(provider);
   }

   boolean hasProvider(Block block) {
      return this.providers.containsKey(block);
   }

   /** Blocos com provider registado por mods NeoForge (exportados para a Transfer API do Fabric). */
   public synchronized java.util.Set<Block> neobridge$blocks() {
      return java.util.Set.copyOf(this.providers.keySet());
   }

   /** So os providers dos mods, sem o fallback para o Fabric (evita voltar ao Fabric em circulo). */
   public T neobridge$provided(Level level, BlockPos pos, BlockState state, BlockEntity blockEntity, C context) {
      List<IBlockCapabilityProvider<T, C>> list = this.providers.get(state.getBlock());
      if (list == null) {
         return null;
      }

      if (blockEntity == null && state.hasBlockEntity()) {
         blockEntity = level.getBlockEntity(pos);
      }

      for (IBlockCapabilityProvider<T, C> provider : list) {
         T result = provider.getCapability(level, pos, state, blockEntity, context);
         if (result != null) {
            return result;
         }
      }

      return null;
   }

   public T getCapability(Level level, BlockPos pos, BlockState state, BlockEntity blockEntity, C context) {
      if (state == null) {
         state = level.getBlockState(pos);
      }

      List<IBlockCapabilityProvider<T, C>> list = this.providers.get(state.getBlock());
      if (list != null) {
         if (blockEntity == null && state.hasBlockEntity()) {
            blockEntity = level.getBlockEntity(pos);
         }

         for (IBlockCapabilityProvider<T, C> provider : list) {
            T result = provider.getCapability(level, pos, state, blockEntity, context);
            if (result != null) {
               return result;
            }
         }
      }

      return CapabilityFallbacks.block(this, level, pos, state, blockEntity, context);
   }
}
