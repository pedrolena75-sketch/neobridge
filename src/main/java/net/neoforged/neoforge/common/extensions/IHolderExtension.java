package net.neoforged.neoforge.common.extensions;

public interface IHolderExtension<T> extends net.neoforged.neoforge.registries.datamaps.IWithData<T> {
   public default net.minecraft.core.Holder<T> getDelegate() {
      return (net.minecraft.core.Holder<T>)dev.neobridge.runtime.LateLink.stub(net.minecraft.core.Holder.class, this, IHolderExtension.class, "net/neoforged/neoforge/common/extensions/IHolderExtension", "getDelegate");
   }
   public default net.minecraft.core.HolderLookup.RegistryLookup<T> unwrapLookup() {
      return (net.minecraft.core.HolderLookup.RegistryLookup<T>)dev.neobridge.runtime.LateLink.stub(net.minecraft.core.HolderLookup.RegistryLookup.class, this, IHolderExtension.class, "net/neoforged/neoforge/common/extensions/IHolderExtension", "unwrapLookup");
   }
   public default net.minecraft.resources.ResourceKey<T> getKey() {
      return (net.minecraft.resources.ResourceKey<T>)dev.neobridge.runtime.LateLink.stub(net.minecraft.resources.ResourceKey.class, this, IHolderExtension.class, "net/neoforged/neoforge/common/extensions/IHolderExtension", "getKey");
   }
}
