/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.extensions;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import dev.neobridge.ext.MenuBridge;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.network.IContainerFactory;

public interface IMenuTypeExtension<T> {
   static <T extends AbstractContainerMenu> MenuType<T> create(IContainerFactory<T> factory) {
      return MenuBridge.createMenuType(factory);
   }

    T create(int windowId, Inventory playerInv, RegistryFriendlyByteBuf extraData);
}
