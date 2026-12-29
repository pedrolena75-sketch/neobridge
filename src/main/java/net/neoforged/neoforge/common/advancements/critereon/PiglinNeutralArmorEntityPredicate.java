/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.advancements.critereon;

public class PiglinNeutralArmorEntityPredicate implements net.minecraft.advancements.critereon.EntitySubPredicate {
   public static final net.neoforged.neoforge.common.advancements.critereon.PiglinNeutralArmorEntityPredicate INSTANCE = null;
   public static final com.mojang.serialization.MapCodec<net.neoforged.neoforge.common.advancements.critereon.PiglinNeutralArmorEntityPredicate> CODEC = null;
   private PiglinNeutralArmorEntityPredicate() {
   }
   public com.mojang.serialization.MapCodec<net.neoforged.neoforge.common.advancements.critereon.PiglinNeutralArmorEntityPredicate> codec() {
      return (com.mojang.serialization.MapCodec<net.neoforged.neoforge.common.advancements.critereon.PiglinNeutralArmorEntityPredicate>)dev.neobridge.runtime.LateLink.stub(com.mojang.serialization.MapCodec.class, this, PiglinNeutralArmorEntityPredicate.class, "net/neoforged/neoforge/common/advancements/critereon/PiglinNeutralArmorEntityPredicate", "codec");
   }
   public boolean matches(net.minecraft.world.entity.Entity p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.world.phys.Vec3 p2) {
      return p0 instanceof net.minecraft.world.entity.LivingEntity living && net.minecraft.world.entity.monster.piglin.PiglinAi.isWearingSafeArmor(living);
   }
}
