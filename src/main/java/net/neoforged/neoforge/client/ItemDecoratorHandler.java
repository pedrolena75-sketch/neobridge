/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.client;

import com.google.common.collect.ImmutableMap;
import java.util.HashMap;
import net.neoforged.fml.ModLoader;
import net.neoforged.neoforge.client.event.RegisterItemDecorationsEvent;
import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/** Decoracoes registradas em RegisterItemDecorationsEvent; desenhadas no fim de GuiGraphics.renderItemDecorations. */
public final class ItemDecoratorHandler {
   private static final Map<Item, ItemDecoratorHandler> BY_ITEM = new IdentityHashMap<>();
   private static final ItemDecoratorHandler EMPTY = new ItemDecoratorHandler();
   private final List<IItemDecorator> decorators = new ArrayList<>();

   private ItemDecoratorHandler() {
   }

   public static synchronized void neobridge$register(Item item, IItemDecorator decorator) {
      BY_ITEM.computeIfAbsent(item, i -> new ItemDecoratorHandler()).decorators.add(decorator);
   }

   public static ItemDecoratorHandler of(ItemStack stack) {
      return BY_ITEM.getOrDefault(stack.getItem(), EMPTY);
   }

   public void render(GuiGraphics guiGraphics, Font font, ItemStack stack, int xOffset, int yOffset) {
      // corre para cada item do inventario em cada frame, quase sempre sem decoracoes: por indice, sem criar um iterador
      for (int i = 0, n = this.decorators.size(); i < n; i++) {
         if (this.decorators.get(i).render(guiGraphics, font, stack, xOffset, yOffset)) {
            RenderSystem.enableDepthTest();
            RenderSystem.enableBlend();
         }
      }
   }
}
