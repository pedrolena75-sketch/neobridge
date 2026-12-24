package net.neoforged.neoforge.registries.holdersets;

public class AndHolderSet<T> extends net.neoforged.neoforge.registries.holdersets.CompositeHolderSet<T> {
   public AndHolderSet(java.util.List<net.minecraft.core.HolderSet<T>> p0) {
      super((java.util.List<net.minecraft.core.HolderSet<T>>)null);
   }
   public AndHolderSet(net.minecraft.core.HolderSet<T>... p0) {
      super((java.util.List<net.minecraft.core.HolderSet<T>>)null);
   }
   public net.neoforged.neoforge.registries.holdersets.HolderSetType type() {
      return null;
   }
   protected java.util.Set<net.minecraft.core.Holder<T>> createSet() {
      return null;
   }
   public java.lang.String toString() {
      return null;
   }

   public static class Type<T> implements net.neoforged.neoforge.registries.holdersets.HolderSetType {
      public Type() {
      }
      public <T> com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.registries.holdersets.ICustomHolderSet<T>> makeCodec(net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<T>> p0, com.mojang.serialization.Codec<net.minecraft.core.Holder<T>> p1, boolean p2) {
         return null;
      }
      public <T> net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, ? extends net.neoforged.neoforge.registries.holdersets.ICustomHolderSet<T>> makeStreamCodec(net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<T>> p0) {
         return null;
      }
   }
}
