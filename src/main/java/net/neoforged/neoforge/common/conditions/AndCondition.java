package net.neoforged.neoforge.common.conditions;

import com.mojang.serialization.MapCodec;
import java.util.List;
import java.util.stream.Collectors;

public record AndCondition(List<ICondition> children) implements ICondition {
   public static final MapCodec<AndCondition> CODEC = ICondition.LIST_CODEC.fieldOf("values").xmap(AndCondition::new, AndCondition::children);

   @Override
   public boolean test(ICondition.IContext context) {
      return this.children.stream().allMatch(c -> c.test(context));
   }

   @Override
   public MapCodec<? extends ICondition> codec() {
      return CODEC;
   }

   @Override
   public String toString() {
      return this.children.stream().map(Object::toString).collect(Collectors.joining(" && "));
   }
}
