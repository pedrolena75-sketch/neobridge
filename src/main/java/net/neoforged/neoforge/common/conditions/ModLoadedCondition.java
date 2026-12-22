package net.neoforged.neoforge.common.conditions;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;

public record ModLoadedCondition(String modid) implements ICondition {
   public static final MapCodec<ModLoadedCondition> CODEC = Codec.STRING.fieldOf("modid").xmap(ModLoadedCondition::new, ModLoadedCondition::modid);

   @Override
   public boolean test(ICondition.IContext context) {
      return NeoForgeConditions.modLoaded(this.modid);
   }

   @Override
   public MapCodec<? extends ICondition> codec() {
      return CODEC;
   }
}
