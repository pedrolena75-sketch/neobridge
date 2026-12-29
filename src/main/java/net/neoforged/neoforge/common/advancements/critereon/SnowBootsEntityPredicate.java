/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.advancements.critereon;

public class SnowBootsEntityPredicate implements net.minecraft.advancements.critereon.EntitySubPredicate {
   public static final net.neoforged.neoforge.common.advancements.critereon.SnowBootsEntityPredicate INSTANCE = null;
   public static final com.mojang.serialization.MapCodec<net.neoforged.neoforge.common.advancements.critereon.SnowBootsEntityPredicate> CODEC = null;
   private SnowBootsEntityPredicate() {
   }
   public com.mojang.serialization.MapCodec<net.neoforged.neoforge.common.advancements.critereon.SnowBootsEntityPredicate> codec() {
      return (com.mojang.serialization.MapCodec<net.neoforged.neoforge.common.advancements.critereon.SnowBootsEntityPredicate>)dev.neobridge.runtime.LateLink.stub(com.mojang.serialization.MapCodec.class, this, SnowBootsEntityPredicate.class, "net/neoforged/neoforge/common/advancements/critereon/SnowBootsEntityPredicate", "codec");
   }
   public boolean matches(net.minecraft.world.entity.Entity p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.world.phys.Vec3 p2) {
      return p0 instanceof net.minecraft.world.entity.LivingEntity living && living.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.FEET).is(net.minecraft.world.item.Items.LEATHER_BOOTS);
   }
}
