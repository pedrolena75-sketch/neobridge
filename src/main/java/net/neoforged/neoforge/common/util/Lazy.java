package net.neoforged.neoforge.common.util;

import java.util.function.Supplier;

public interface Lazy<T> extends Supplier<T> {
   static <T> Lazy<T> of(Supplier<T> supplier) {
      return new Lazy<>() {
         private Supplier<T> source = supplier;
         private T value;

         @Override
         public synchronized T get() {
            if (this.source != null) {
               this.value = this.source.get();
               this.source = null;
            }

            return this.value;
         }

         @Override
         public synchronized void invalidate() {
            this.source = supplier;
            this.value = null;
         }
      };
   }

   static <T> Lazy<T> concurrentOf(Supplier<T> supplier) {
      return of(supplier);
   }

   default void invalidate() {
   }
}
