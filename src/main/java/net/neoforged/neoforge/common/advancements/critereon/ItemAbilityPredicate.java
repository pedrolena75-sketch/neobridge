/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.advancements.critereon;

import com.mojang.serialization.Codec;
import net.minecraft.advancements.critereon.ItemSubPredicate;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.ItemAbility;

public record ItemAbilityPredicate(ItemAbility action) implements ItemSubPredicate {
    public static final Codec<ItemAbilityPredicate> CODEC = ItemAbility.CODEC.xmap(ItemAbilityPredicate::new, ItemAbilityPredicate::action);
    public static final Type<ItemAbilityPredicate> TYPE = new Type<>(ItemAbilityPredicate.CODEC);

    @Override
    public boolean matches(ItemStack stack) {
        return ((net.neoforged.neoforge.common.extensions.IItemStackExtension)(Object)stack).canPerformAction(action);
    }
}
