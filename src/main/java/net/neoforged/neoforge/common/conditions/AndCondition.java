package net.neoforged.neoforge.common.conditions;

public final class AndCondition implements net.neoforged.neoforge.common.conditions.ICondition {
   private java.util.List<net.neoforged.neoforge.common.conditions.ICondition> children;
   public static final com.mojang.serialization.MapCodec<net.neoforged.neoforge.common.conditions.AndCondition> CODEC = null;
   public AndCondition(java.util.List<net.neoforged.neoforge.common.conditions.ICondition> p0) {
      this.children = p0;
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
   public final int hashCode() {
      return 0;
   }
   public final boolean equals(java.lang.Object p0) {
      return false;
   }
   public java.util.List<net.neoforged.neoforge.common.conditions.ICondition> children() {
      return null;
   }
}
