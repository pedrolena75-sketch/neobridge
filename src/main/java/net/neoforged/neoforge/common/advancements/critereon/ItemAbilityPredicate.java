/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.advancements.critereon;

public final class ItemAbilityPredicate implements net.minecraft.advancements.critereon.ItemSubPredicate {
   private net.neoforged.neoforge.common.ItemAbility action;
   public static final com.mojang.serialization.Codec<net.neoforged.neoforge.common.advancements.critereon.ItemAbilityPredicate> CODEC = null;
   public static final net.minecraft.advancements.critereon.ItemSubPredicate.Type<net.neoforged.neoforge.common.advancements.critereon.ItemAbilityPredicate> TYPE = null;
   public ItemAbilityPredicate(net.neoforged.neoforge.common.ItemAbility p0) {
      this.action = p0;
   }
   public boolean matches(net.minecraft.world.item.ItemStack p0) {
      return ((net.neoforged.neoforge.common.extensions.IItemStackExtension)(Object)p0).canPerformAction(this.action);
   }
   public final java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, ItemAbilityPredicate.class, "net/neoforged/neoforge/common/advancements/critereon/ItemAbilityPredicate", "toString");
   }
   public final int hashCode() {
      return java.util.Objects.hash(this.action);
   }
   public final boolean equals(java.lang.Object p0) {
      return p0 instanceof ItemAbilityPredicate other && java.util.Objects.equals(this.action, other.action);
   }
   public net.neoforged.neoforge.common.ItemAbility action() {
      return (net.neoforged.neoforge.common.ItemAbility)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.ItemAbility.class, this, ItemAbilityPredicate.class, "net/neoforged/neoforge/common/advancements/critereon/ItemAbilityPredicate", "action");
   }
}
