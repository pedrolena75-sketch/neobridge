/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public interface IContainerFactory<T extends AbstractContainerMenu> extends MenuType.MenuSupplier<T> {
   /** A forma do Forge. Um lambda feito para la so traz esta, e um do NeoForge so traz a de baixo: o jogo chama a de baixo. */
   T create(int windowId, Inventory inv, net.minecraft.network.FriendlyByteBuf data);

   default T create(int windowId, Inventory inv, RegistryFriendlyByteBuf data) {
      return this.create(windowId, inv, (net.minecraft.network.FriendlyByteBuf)data);
   }

   @Override
   default T create(int windowId, Inventory inv) {
      return this.create(windowId, inv, (RegistryFriendlyByteBuf)null);
   }
}
