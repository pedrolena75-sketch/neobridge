package net.neoforged.neoforge.common.conditions;

public final class FalseCondition implements net.neoforged.neoforge.common.conditions.ICondition {
   public static final net.neoforged.neoforge.common.conditions.FalseCondition INSTANCE = null;
   public static final com.mojang.serialization.MapCodec<net.neoforged.neoforge.common.conditions.FalseCondition> CODEC = null;
   private FalseCondition() {
   }
   public boolean test(net.neoforged.neoforge.common.conditions.ICondition.IContext p0) {
      return false;
   }
   public com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.common.conditions.ICondition> codec() {
      return (com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.common.conditions.ICondition>)dev.neobridge.runtime.LateLink.stub(com.mojang.serialization.MapCodec.class, this, FalseCondition.class, "net/neoforged/neoforge/common/conditions/FalseCondition", "codec");
   }
   public java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, FalseCondition.class, "net/neoforged/neoforge/common/conditions/FalseCondition", "toString");
   }
}
