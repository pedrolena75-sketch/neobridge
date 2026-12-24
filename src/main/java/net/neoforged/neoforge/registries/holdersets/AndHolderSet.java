package net.neoforged.neoforge.registries.holdersets;

public class AndHolderSet<T> extends net.neoforged.neoforge.registries.holdersets.CompositeHolderSet<T> {
   public AndHolderSet(java.util.List<net.minecraft.core.HolderSet<T>> p0) {
      super((java.util.List<net.minecraft.core.HolderSet<T>>)null);
   }
   public AndHolderSet(net.minecraft.core.HolderSet<T>... p0) {
      super((java.util.List<net.minecraft.core.HolderSet<T>>)null);
   }
   public net.neoforged.neoforge.registries.holdersets.HolderSetType type() {
      return (net.neoforged.neoforge.registries.holdersets.HolderSetType)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.registries.holdersets.HolderSetType.class, this, AndHolderSet.class, "net/neoforged/neoforge/registries/holdersets/AndHolderSet", "type");
   }
   protected java.util.Set<net.minecraft.core.Holder<T>> createSet() {
      return (java.util.Set<net.minecraft.core.Holder<T>>)dev.neobridge.runtime.LateLink.stub(java.util.Set.class, this, AndHolderSet.class, "net/neoforged/neoforge/registries/holdersets/AndHolderSet", "createSet");
   }
   public java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, AndHolderSet.class, "net/neoforged/neoforge/registries/holdersets/AndHolderSet", "toString");
   }

   public static class Type<T> implements net.neoforged.neoforge.registries.holdersets.HolderSetType {
      public Type() {
      }
      public <T> com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.registries.holdersets.ICustomHolderSet<T>> makeCodec(net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<T>> p0, com.mojang.serialization.Codec<net.minecraft.core.Holder<T>> p1, boolean p2) {
         return (com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.registries.holdersets.ICustomHolderSet<T>>)dev.neobridge.runtime.LateLink.stub(com.mojang.serialization.MapCodec.class, this, AndHolderSet.Type.class, "net/neoforged/neoforge/registries/holdersets/AndHolderSet$Type", "makeCodec");
      }
      public <T> net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, ? extends net.neoforged.neoforge.registries.holdersets.ICustomHolderSet<T>> makeStreamCodec(net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<T>> p0) {
         return (net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, ? extends net.neoforged.neoforge.registries.holdersets.ICustomHolderSet<T>>)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.codec.StreamCodec.class, this, AndHolderSet.Type.class, "net/neoforged/neoforge/registries/holdersets/AndHolderSet$Type", "makeStreamCodec");
      }
   }
   
   // Gerado para o 1.21.4: o AndHolderSet so declarava a forma publica e este
   // metodo abstrato do supertipo ficou por implementar.
   public boolean isBound() {
      return false;
   }
}
