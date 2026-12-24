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
      return (com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.common.conditions.ICondition>)dev.neobridge.runtime.LateLink.stub(com.mojang.serialization.MapCodec.class, this, TrueCondition.class, "net/neoforged/neoforge/common/conditions/TrueCondition", "codec");
   }
   public java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, TrueCondition.class, "net/neoforged/neoforge/common/conditions/TrueCondition", "toString");
   }
}
