package net.neoforged.neoforge.common.conditions;

public final class TrueCondition implements net.neoforged.neoforge.common.conditions.ICondition {
   public static final net.neoforged.neoforge.common.conditions.TrueCondition INSTANCE = null;
   public static com.mojang.serialization.MapCodec<net.neoforged.neoforge.common.conditions.TrueCondition> CODEC;
   private TrueCondition() {
   }
   public boolean test(net.neoforged.neoforge.common.conditions.ICondition.IContext p0) {
      return false;
   }
   public com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.common.conditions.ICondition> codec() {
      return null;
   }
   public java.lang.String toString() {
      return null;
   }
}
