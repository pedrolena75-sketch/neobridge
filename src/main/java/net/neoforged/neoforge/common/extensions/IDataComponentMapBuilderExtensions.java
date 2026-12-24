package net.neoforged.neoforge.common.extensions;

public interface IDataComponentMapBuilderExtensions {
   public default <T> net.minecraft.core.component.DataComponentMap.Builder set(java.util.function.Supplier<? extends net.minecraft.core.component.DataComponentType<T>> p0, T p1) {
      return null;
   }
}
