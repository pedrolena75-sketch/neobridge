package net.neoforged.neoforge.common.extensions;

public interface IHolderLookupProviderExtension {
   public default <T> net.minecraft.core.Holder<T> holderOrThrow(net.minecraft.resources.ResourceKey<T> p0) {
      return (net.minecraft.core.Holder<T>)dev.neobridge.runtime.LateLink.stub(net.minecraft.core.Holder.class, this, IHolderLookupProviderExtension.class, "net/neoforged/neoforge/common/extensions/IHolderLookupProviderExtension", "holderOrThrow");
   }
   public default <T> java.util.Optional<net.minecraft.core.Holder.Reference<T>> holder(net.minecraft.resources.ResourceKey<T> p0) {
      return (java.util.Optional<net.minecraft.core.Holder.Reference<T>>)dev.neobridge.runtime.LateLink.stub(java.util.Optional.class, this, IHolderLookupProviderExtension.class, "net/neoforged/neoforge/common/extensions/IHolderLookupProviderExtension", "holder");
   }
}
