package net.neoforged.neoforge.common.conditions;

import com.mojang.serialization.MapCodec;

public record NotCondition(ICondition value) implements ICondition {
   public static final MapCodec<NotCondition> CODEC = ICondition.CODEC.fieldOf("value").xmap(NotCondition::new, NotCondition::value);

   @Override
   public boolean test(ICondition.IContext context) {
      return !this.value.test(context);
   }

   @Override
   public MapCodec<? extends ICondition> codec() {
      return CODEC;
   }
}
