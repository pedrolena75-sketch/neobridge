package net.neoforged.neoforge.common.extensions;

public interface IItemPropertiesExtensions {
   public default <T> net.minecraft.world.item.Item.Properties component(java.util.function.Supplier<? extends net.minecraft.core.component.DataComponentType<T>> p0, T p1) {
      return null;
   }
}
