/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.client.event;

import java.util.List;
import java.util.Map;
import net.minecraft.world.item.Item;
import org.jetbrains.annotations.ApiStatus;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.event.IModBusEvent;
import net.neoforged.neoforge.client.IItemDecorator;
import net.neoforged.neoforge.client.ItemDecoratorHandler;

public class RegisterItemDecorationsEvent extends Event implements IModBusEvent {
   public void register(ItemLike itemLike, IItemDecorator decorator) {
      ItemDecoratorHandler.neobridge$register(itemLike.asItem(), decorator);
   }
}
