package net.neoforged.neoforge.common.extensions;

public interface IHolderLookupProviderExtension {
   public default <T> net.minecraft.core.Holder<T> holderOrThrow(net.minecraft.resources.ResourceKey<T> p0) {
      return null;
   }
   public default <T> java.util.Optional<net.minecraft.core.Holder.Reference<T>> holder(net.minecraft.resources.ResourceKey<T> p0) {
      return null;
   }
}
