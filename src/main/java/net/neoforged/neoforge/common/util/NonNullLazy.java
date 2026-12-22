package net.neoforged.neoforge.common.util;

/** Do Forge; o NeoForge tem o Lazy, mas nao esta versao. Calcula uma vez e guarda. */
public interface NonNullLazy<T> extends NonNullSupplier<T> {
   static <T> NonNullLazy<T> of(NonNullSupplier<T> supplier) {
      return new NonNullLazy<T>() {
         private volatile Object value;

         @Override
         @SuppressWarnings("unchecked")
         public T get() {
            Object result = this.value;
            if (result == null) {
               synchronized (this) {
                  result = this.value;
                  if (result == null) {
                     result = supplier.get();
                     this.value = result;
                  }
               }
            }

            return (T)result;
         }
      };
   }

   static <T> NonNullLazy<T> concurrentOf(NonNullSupplier<T> supplier) {
      return of(supplier);
   }
}
