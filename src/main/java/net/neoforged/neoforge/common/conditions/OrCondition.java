package net.neoforged.neoforge.common.conditions;

import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.stream.Collectors;

public record OrCondition(List<ICondition> values) implements ICondition {
   public static final MapCodec<OrCondition> CODEC = ICondition.LIST_CODEC.fieldOf("values").xmap(OrCondition::new, OrCondition::values);

   @Override
   public boolean test(ICondition.IContext context) {
      return this.values.stream().anyMatch(c -> c.test(context));
   }

   @Override
   public MapCodec<? extends ICondition> codec() {
      return CODEC;
   }

   @Override
   public String toString() {
      return this.values.stream().map(Object::toString).collect(Collectors.joining(" || "));
   }
}
