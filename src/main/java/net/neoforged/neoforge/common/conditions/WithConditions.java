package net.neoforged.neoforge.common.conditions;

import java.util.List;

public record WithConditions<A>(List<ICondition> conditions, A carrier) {
   public WithConditions(A carrier, ICondition... conditions) {
      this(List.of(conditions), carrier);
   }

   public WithConditions(A carrier) {
      this(List.of(), carrier);
   }

   public static <A> WithConditions.Builder<A> builder(A carrier) {
      return new WithConditions.Builder<A>().withCarrier(carrier);
   }

   public static class Builder<T> {
      private final java.util.ArrayList<ICondition> conditions = new java.util.ArrayList<>();
      private T carrier;

      public WithConditions.Builder<T> addCondition(ICondition... condition) {
         this.conditions.addAll(List.of(condition));
         return this;
      }

      public WithConditions.Builder<T> withCarrier(T carrier) {
         this.carrier = carrier;
         return this;
      }

      public WithConditions<T> build() {
         return new WithConditions<>(List.copyOf(this.conditions), this.carrier);
      }
   }
}
