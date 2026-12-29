/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.advancements.critereon;

public class PiglinCurrencyItemPredicate implements net.minecraft.advancements.critereon.ItemSubPredicate {
   public static final net.neoforged.neoforge.common.advancements.critereon.PiglinCurrencyItemPredicate INSTANCE = null;
   public static final com.mojang.serialization.Codec<net.neoforged.neoforge.common.advancements.critereon.PiglinCurrencyItemPredicate> CODEC = null;
   public static final net.minecraft.advancements.critereon.ItemSubPredicate.Type<net.neoforged.neoforge.common.advancements.critereon.PiglinCurrencyItemPredicate> TYPE = null;
   private PiglinCurrencyItemPredicate() {
   }
   public boolean matches(net.minecraft.world.item.ItemStack p0) {
      return p0.is(net.minecraft.world.entity.monster.piglin.PiglinAi.BARTERING_ITEM);
   }
}
