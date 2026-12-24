package net.neoforged.neoforge.common.extensions;

public interface IDataComponentMapBuilderExtensions {
   public default <T> net.minecraft.core.component.DataComponentMap.Builder set(java.util.function.Supplier<? extends net.minecraft.core.component.DataComponentType<T>> p0, T p1) {
      return (net.minecraft.core.component.DataComponentMap.Builder)dev.neobridge.runtime.LateLink.stub(net.minecraft.core.component.DataComponentMap.Builder.class, this, IDataComponentMapBuilderExtensions.class, "net/neoforged/neoforge/common/extensions/IDataComponentMapBuilderExtensions", "set");
   }
}
