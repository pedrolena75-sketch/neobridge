package net.neoforged.neoforge.common.extensions;

public interface IDataComponentHolderExtension {
   public default <T> T get(java.util.function.Supplier<? extends net.minecraft.core.component.DataComponentType<? extends T>> p0) {
      return (T)dev.neobridge.runtime.LateLink.stub(Object.class, this, IDataComponentHolderExtension.class, "net/neoforged/neoforge/common/extensions/IDataComponentHolderExtension", "get");
   }
   public default <T> T getOrDefault(java.util.function.Supplier<? extends net.minecraft.core.component.DataComponentType<? extends T>> p0, T p1) {
      return (T)dev.neobridge.runtime.LateLink.stub(Object.class, this, IDataComponentHolderExtension.class, "net/neoforged/neoforge/common/extensions/IDataComponentHolderExtension", "getOrDefault");
   }
   public default boolean has(java.util.function.Supplier<? extends net.minecraft.core.component.DataComponentType<?>> p0) {
      return false;
   }
   public default <T extends net.minecraft.world.item.component.TooltipProvider> void addToTooltip(net.minecraft.core.component.DataComponentType<T> p0, net.minecraft.world.item.Item.TooltipContext p1, java.util.function.Consumer<net.minecraft.network.chat.Component> p2, net.minecraft.world.item.TooltipFlag p3) {
   }
   public default <T extends net.minecraft.world.item.component.TooltipProvider> void addToTooltip(java.util.function.Supplier<? extends net.minecraft.core.component.DataComponentType<T>> p0, net.minecraft.world.item.Item.TooltipContext p1, java.util.function.Consumer<net.minecraft.network.chat.Component> p2, net.minecraft.world.item.TooltipFlag p3) {
   }
}
