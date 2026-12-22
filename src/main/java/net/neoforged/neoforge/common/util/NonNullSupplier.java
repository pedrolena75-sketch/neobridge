package net.neoforged.neoforge.common.util;

/** Do Forge; o NeoForge nao tem. Igual a um Supplier que nunca devolve null. */
@FunctionalInterface
public interface NonNullSupplier<T> {
   T get();

   static <T> NonNullSupplier<T> of(java.util.function.Supplier<T> supplier) {
      return supplier::get;
   }
}
