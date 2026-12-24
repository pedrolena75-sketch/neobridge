package net.neoforged.neoforge.common.extensions;

public interface IHolderExtension<T> extends net.neoforged.neoforge.registries.datamaps.IWithData<T> {
   public default net.minecraft.core.Holder<T> getDelegate() {
      return null;
   }
   public default net.minecraft.core.HolderLookup.RegistryLookup<T> unwrapLookup() {
      return null;
   }
   public default net.minecraft.resources.ResourceKey<T> getKey() {
      return null;
   }
}
