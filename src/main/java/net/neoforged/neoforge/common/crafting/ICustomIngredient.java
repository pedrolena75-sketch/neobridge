/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.crafting;

import dev.neobridge.compat.CustomIngredientBridge;
import java.util.stream.Stream;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.display.SlotDisplay;

public interface ICustomIngredient {
   boolean test(ItemStack stack);

   /** A forma do 1.21.4. Quem ainda so tem o getItems do 1.21.1 fica servido pela mesma via. */
   default Stream<Holder<Item>> items() {
      return this.getItems().map(ItemStack::getItemHolder);
   }

   default Stream<ItemStack> getItems() {
      return this.items().map(ItemStack::new);
   }

   boolean isSimple();

   IngredientType<?> getType();

   /** O que o livro de receitas mostra neste ingrediente. */
   default SlotDisplay display() {
      return new SlotDisplay.Composite(this.items().<SlotDisplay>map(SlotDisplay.ItemSlotDisplay::new).toList());
   }

   /** Vira um Ingredient vanilla apoiado na API CustomIngredient do Fabric. */
   default Ingredient toVanilla() {
      return CustomIngredientBridge.toVanilla(this);
   }
}
