/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.loot;

import java.util.Set;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;
import net.minecraft.world.level.storage.loot.predicates.LootItemConditionType;
import net.neoforged.neoforge.common.ItemAbility;

// Condicao de loot do NeoForge; existe para que mods (ex.: mixin acessor do Jade) a encontrem. Nao e registrada.
public class CanItemPerformAbility implements LootItemCondition {
   final ItemAbility ability;

   public CanItemPerformAbility(ItemAbility ability) {
      this.ability = ability;
   }

   public static LootItemCondition.Builder canItemPerformAbility(ItemAbility ability) {
      return () -> new CanItemPerformAbility(ability);
   }

   @Override
   public LootItemConditionType getType() {
      throw new UnsupportedOperationException("neoforge:can_item_perform_ability nao e registrada pelo NeoBridge");
   }

   @Override
   public Set<ContextKey<?>> getReferencedContextParams() {
      return Set.of(LootContextParams.TOOL);
   }

   @Override
   public boolean test(LootContext context) {
      ItemStack tool = context.getOptionalParameter(LootContextParams.TOOL);
      return tool != null && ((net.neoforged.neoforge.common.extensions.IItemStackExtension)(Object)tool).canPerformAction(this.ability);
   }
}
