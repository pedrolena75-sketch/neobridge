package net.neoforged.neoforge.common.util;

@FunctionalInterface
public interface TriPredicate<T, U, V> {
   boolean test(T t, U u, V v);
}
