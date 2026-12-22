package net.neoforged.neoforge.common.util;

/** Do Forge; o NeoForge nao tem. */
@FunctionalInterface
public interface NonNullPredicate<T> {
   boolean test(T value);
}
