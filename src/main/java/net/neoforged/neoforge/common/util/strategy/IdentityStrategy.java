package net.neoforged.neoforge.common.util.strategy;

public class IdentityStrategy implements it.unimi.dsi.fastutil.Hash.Strategy<java.lang.Object> {
   public static final it.unimi.dsi.fastutil.Hash.Strategy<? super java.lang.Object> IDENTITY = null;
   private IdentityStrategy() {
   }
   public int hashCode(java.lang.Object p0) {
      return 0;
   }
   public boolean equals(java.lang.Object p0, java.lang.Object p1) {
      return false;
   }
}
