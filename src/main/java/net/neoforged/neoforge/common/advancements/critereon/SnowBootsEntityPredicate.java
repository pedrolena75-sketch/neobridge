package net.neoforged.neoforge.common.advancements.critereon;

public class SnowBootsEntityPredicate implements net.minecraft.advancements.critereon.EntitySubPredicate {
   public static final net.neoforged.neoforge.common.advancements.critereon.SnowBootsEntityPredicate INSTANCE = new net.neoforged.neoforge.common.advancements.critereon.SnowBootsEntityPredicate();
   public static final com.mojang.serialization.MapCodec<net.neoforged.neoforge.common.advancements.critereon.SnowBootsEntityPredicate> CODEC = com.mojang.serialization.MapCodec.unit(INSTANCE);
   private SnowBootsEntityPredicate() {
   }
   public com.mojang.serialization.MapCodec<net.neoforged.neoforge.common.advancements.critereon.SnowBootsEntityPredicate> codec() {
      return CODEC;
   }
   public boolean matches(net.minecraft.world.entity.Entity p0, net.minecraft.server.level.ServerLevel p1, net.minecraft.world.phys.Vec3 p2) {
      return p0 instanceof net.minecraft.world.entity.LivingEntity living && living.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.FEET).is(net.minecraft.world.item.Items.LEATHER_BOOTS);
   }
}
