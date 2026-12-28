package net.neoforged.neoforge.common.advancements.critereon;

public class PiglinNeutralArmorEntityPredicate implements net.minecraft.advancements.critereon.EntitySubPredicate {
   public static final net.neoforged.neoforge.common.advancements.critereon.PiglinNeutralArmorEntityPredicate INSTANCE = new net.neoforged.neoforge.common.advancements.critereon.PiglinNeutralArmorEntityPredicate();
   public static final com.mojang.serialization.MapCodec<net.neoforged.neoforge.common.advancements.critereon.PiglinNeutralArmorEntityPredicate> CODEC = com.mojang.serialization.MapCodec.unit(INSTANCE);
   private PiglinNeutralArmorEntityPredicate() {
   }
   public com.mojang.serialization.MapCodec<net.neoforged.neoforge.common.advancements.critereon.PiglinNeutralArmorEntityPredicate> codec() {
      return CODEC;
   }
   public boolean matches(net.minecraft.world.entity.Entity p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.world.phys.Vec3 p2) {
      return p0 instanceof net.minecraft.world.entity.LivingEntity living && net.minecraft.world.entity.monster.piglin.PiglinAi.isWearingGold(living);
   }
}
