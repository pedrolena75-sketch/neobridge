package net.neoforged.neoforge.common.advancements.critereon;

public class PiglinCurrencyItemPredicate implements net.minecraft.advancements.critereon.ItemSubPredicate {
   public static final net.neoforged.neoforge.common.advancements.critereon.PiglinCurrencyItemPredicate INSTANCE = new net.neoforged.neoforge.common.advancements.critereon.PiglinCurrencyItemPredicate();
   public static final com.mojang.serialization.Codec<net.neoforged.neoforge.common.advancements.critereon.PiglinCurrencyItemPredicate> CODEC = com.mojang.serialization.Codec.unit(INSTANCE);
   public static final net.minecraft.advancements.critereon.ItemSubPredicate.Type<net.neoforged.neoforge.common.advancements.critereon.PiglinCurrencyItemPredicate> TYPE = new net.minecraft.advancements.critereon.ItemSubPredicate.Type<>(CODEC);
   private PiglinCurrencyItemPredicate() {
   }
   public boolean matches(net.minecraft.world.item.ItemStack p0) {
      return p0.is(net.minecraft.world.entity.monster.piglin.PiglinAi.BARTERING_ITEM);
   }
}
