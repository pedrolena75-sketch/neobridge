package net.neoforged.neoforge.registries.holdersets;

public class OrHolderSet<T> extends net.neoforged.neoforge.registries.holdersets.CompositeHolderSet<T> {
   public OrHolderSet(java.util.List<net.minecraft.core.HolderSet<T>> p0) {
      super((java.util.List<net.minecraft.core.HolderSet<T>>)null);
   }
   public OrHolderSet(net.minecraft.core.HolderSet<T>... p0) {
      super((java.util.List<net.minecraft.core.HolderSet<T>>)null);
   }
   public net.neoforged.neoforge.registries.holdersets.HolderSetType type() {
      return (net.neoforged.neoforge.registries.holdersets.HolderSetType)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.registries.holdersets.HolderSetType.class, this, OrHolderSet.class, "net/neoforged/neoforge/registries/holdersets/OrHolderSet", "type");
   }
   protected java.util.Set<net.minecraft.core.Holder<T>> createSet() {
      return (java.util.Set<net.minecraft.core.Holder<T>>)dev.neobridge.runtime.LateLink.stub(java.util.Set.class, this, OrHolderSet.class, "net/neoforged/neoforge/registries/holdersets/OrHolderSet", "createSet");
   }
   public java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, OrHolderSet.class, "net/neoforged/neoforge/registries/holdersets/OrHolderSet", "toString");
   }

   public static class Type<T> implements net.neoforged.neoforge.registries.holdersets.HolderSetType {
      public Type() {
      }
      public <T> com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.registries.holdersets.ICustomHolderSet<T>> makeCodec(net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<T>> p0, com.mojang.serialization.Codec<net.minecraft.core.Holder<T>> p1, boolean p2) {
         return (com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.registries.holdersets.ICustomHolderSet<T>>)dev.neobridge.runtime.LateLink.stub(com.mojang.serialization.MapCodec.class, this, OrHolderSet.Type.class, "net/neoforged/neoforge/registries/holdersets/OrHolderSet$Type", "makeCodec");
      }
      public <T> net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, ? extends net.neoforged.neoforge.registries.holdersets.ICustomHolderSet<T>> makeStreamCodec(net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<T>> p0) {
         return (net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, ? extends net.neoforged.neoforge.registries.holdersets.ICustomHolderSet<T>>)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.codec.StreamCodec.class, this, OrHolderSet.Type.class, "net/neoforged/neoforge/registries/holdersets/OrHolderSet$Type", "makeStreamCodec");
      }
   }
   
   // Gerado para o 1.21.4: o OrHolderSet so declarava a forma publica e este
   // metodo abstrato do supertipo ficou por implementar.
   public boolean isBound() {
      return false;
   }
}
