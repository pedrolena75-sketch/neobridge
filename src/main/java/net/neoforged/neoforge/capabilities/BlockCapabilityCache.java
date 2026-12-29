/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.capabilities;

import dev.neobridge.ext.CapabilityListeners;
import java.util.function.BooleanSupplier;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;

// Sem guardar o valor (blocos de mods Fabric nao avisam quando mudam): cada consulta resolve a capability de novo, e a
// escuta so serve para avisar o mod uma vez por cada consulta, como no NeoForge.
public final class BlockCapabilityCache<T, C> {
   private final BlockCapability<T, C> capability;
   private final ServerLevel level;
   private final BlockPos pos;
   private final C context;
   // o registo do nivel so o segura por uma referencia fraca
   private ICapabilityInvalidationListener listener;
   private boolean queried;

   private BlockCapabilityCache(BlockCapability<T, C> capability, ServerLevel level, BlockPos pos, C context) {
      this.capability = capability;
      this.level = level;
      this.pos = pos.immutable();
      this.context = context;
   }

   public static <T, C> BlockCapabilityCache<T, C> create(BlockCapability<T, C> capability, ServerLevel level, BlockPos pos, C context) {
      return new BlockCapabilityCache<>(capability, level, pos, context);
   }

   public static <T, C> BlockCapabilityCache<T, C> create(
      BlockCapability<T, C> capability, ServerLevel level, BlockPos pos, C context, BooleanSupplier isValid, Runnable invalidationListener
   ) {
      BlockCapabilityCache<T, C> cache = new BlockCapabilityCache<>(capability, level, pos, context);
      cache.listener = () -> {
         boolean notify = cache.queried;
         cache.queried = false;
         if (!isValid.getAsBoolean()) {
            return false;
         }

         if (notify) {
            invalidationListener.run();
         }

         return true;
      };
      ((CapabilityListeners)level).registerCapabilityListener(cache.pos, cache.listener);
      return cache;
   }

   public ServerLevel level() {
      return this.level;
   }

   public BlockPos pos() {
      return this.pos;
   }

   public C context() {
      return this.context;
   }

   public T getCapability() {
      this.queried = true;
      return this.level.isLoaded(this.pos) ? this.capability.getCapability(this.level, this.pos, null, null, this.context) : null;
   }
}
