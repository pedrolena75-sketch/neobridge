package net.neoforged.neoforge.common.util;

/** Do Forge; o NeoForge nao tem. */
@FunctionalInterface
public interface NonNullConsumer<T> {
   void accept(T value);
}
