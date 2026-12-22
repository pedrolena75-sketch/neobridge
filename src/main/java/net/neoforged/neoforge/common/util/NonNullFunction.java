package net.neoforged.neoforge.common.util;

/** Do Forge; o NeoForge nao tem. */
@FunctionalInterface
public interface NonNullFunction<T, R> {
   R apply(T value);
}
