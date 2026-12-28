package net.neoforged.neoforge.common.util.strategy;

import it.unimi.dsi.fastutil.Hash;

public class BasicStrategy implements Hash.Strategy<Object> {
   public static final Hash.Strategy<? super Object> BASIC = new BasicStrategy();

   private BasicStrategy() {
   }

   @Override
   public int hashCode(Object o) {
      return java.util.Objects.hashCode(o);
   }

   @Override
   public boolean equals(Object a, Object b) {
      return java.util.Objects.equals(a, b);
   }
}
