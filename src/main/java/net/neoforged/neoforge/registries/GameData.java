/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.registries;

import net.minecraft.core.IdMapper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class GameData {
   private GameData() {
   }

   /** Ha mods que se metem aqui para saber quando cada registo acabou (o SuperMartijn642's Core Lib). */
   public static void postRegisterEvents() {
      for (net.minecraft.core.Registry<?> registry : dev.neobridge.NeoModManager.registrationOrder()) {
         RegisterEvent registerEvent = new RegisterEvent(registry.key(), registry);
         net.neoforged.fml.ModLoader.postEventWrapContainerInModOrder(registerEvent);
      }
   }

   public static IdMapper<BlockState> getBlockStateIDMap() {
      return Block.BLOCK_STATE_REGISTRY;
   }
}
