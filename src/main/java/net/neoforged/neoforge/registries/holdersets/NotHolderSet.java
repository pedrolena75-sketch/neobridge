package net.neoforged.neoforge.registries.holdersets;

public class NotHolderSet<T> implements net.neoforged.neoforge.registries.holdersets.ICustomHolderSet<T> {
   private java.util.List<java.lang.Runnable> owners;
   private net.minecraft.core.HolderLookup.RegistryLookup<T> registryLookup;
   private net.minecraft.core.HolderSet<T> value;
   private java.util.List<net.minecraft.core.Holder<T>> list;
   public NotHolderSet(net.minecraft.core.HolderLookup.RegistryLookup<T> p0, net.minecraft.core.HolderSet<T> p1) {
      this.owners = null;
      this.registryLookup = p0;
      this.value = p1;
   }
   public net.minecraft.core.HolderLookup.RegistryLookup<T> registryLookup() {
      return (net.minecraft.core.HolderLookup.RegistryLookup<T>)dev.neobridge.runtime.LateLink.stub(net.minecraft.core.HolderLookup.RegistryLookup.class, this, NotHolderSet.class, "net/neoforged/neoforge/registries/holdersets/NotHolderSet", "registryLookup");
   }
   public net.minecraft.core.HolderSet<T> value() {
      return (net.minecraft.core.HolderSet<T>)dev.neobridge.runtime.LateLink.stub(net.minecraft.core.HolderSet.class, this, NotHolderSet.class, "net/neoforged/neoforge/registries/holdersets/NotHolderSet", "value");
   }
   public net.neoforged.neoforge.registries.holdersets.HolderSetType type() {
      return (net.neoforged.neoforge.registries.holdersets.HolderSetType)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.registries.holdersets.HolderSetType.class, this, NotHolderSet.class, "net/neoforged/neoforge/registries/holdersets/NotHolderSet", "type");
   }
   public void addInvalidationListener(java.lang.Runnable p0) {
   }
   public java.util.Iterator<net.minecraft.core.Holder<T>> iterator() {
      return (java.util.Iterator<net.minecraft.core.Holder<T>>)dev.neobridge.runtime.LateLink.stub(java.util.Iterator.class, this, NotHolderSet.class, "net/neoforged/neoforge/registries/holdersets/NotHolderSet", "iterator");
   }
   public java.util.stream.Stream<net.minecraft.core.Holder<T>> stream() {
      return (java.util.stream.Stream<net.minecraft.core.Holder<T>>)dev.neobridge.runtime.LateLink.stub(java.util.stream.Stream.class, this, NotHolderSet.class, "net/neoforged/neoforge/registries/holdersets/NotHolderSet", "stream");
   }
   public int size() {
      return 0;
   }
   public com.mojang.datafixers.util.Either<net.minecraft.tags.TagKey<T>, java.util.List<net.minecraft.core.Holder<T>>> unwrap() {
      return (com.mojang.datafixers.util.Either<net.minecraft.tags.TagKey<T>, java.util.List<net.minecraft.core.Holder<T>>>)dev.neobridge.runtime.LateLink.stub(com.mojang.datafixers.util.Either.class, this, NotHolderSet.class, "net/neoforged/neoforge/registries/holdersets/NotHolderSet", "unwrap");
   }
   public java.util.Optional<net.minecraft.core.Holder<T>> getRandomElement(net.minecraft.util.RandomSource p0) {
      return (java.util.Optional<net.minecraft.core.Holder<T>>)dev.neobridge.runtime.LateLink.stub(java.util.Optional.class, this, NotHolderSet.class, "net/neoforged/neoforge/registries/holdersets/NotHolderSet", "getRandomElement");
   }
   public net.minecraft.core.Holder<T> get(int p0) {
      return (net.minecraft.core.Holder<T>)dev.neobridge.runtime.LateLink.stub(net.minecraft.core.Holder.class, this, NotHolderSet.class, "net/neoforged/neoforge/registries/holdersets/NotHolderSet", "get");
   }
   public boolean contains(net.minecraft.core.Holder<T> p0) {
      return false;
   }
   public boolean canSerializeIn(net.minecraft.core.HolderOwner<T> p0) {
      return false;
   }
   public java.util.Optional<net.minecraft.tags.TagKey<T>> unwrapKey() {
      return (java.util.Optional<net.minecraft.tags.TagKey<T>>)dev.neobridge.runtime.LateLink.stub(java.util.Optional.class, this, NotHolderSet.class, "net/neoforged/neoforge/registries/holdersets/NotHolderSet", "unwrapKey");
   }
   public java.lang.String toString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, NotHolderSet.class, "net/neoforged/neoforge/registries/holdersets/NotHolderSet", "toString");
   }
   private java.util.List<net.minecraft.core.Holder<T>> getList() {
      return this.list;
   }
   private void invalidate() {
   }

   public static class Type<T> implements net.neoforged.neoforge.registries.holdersets.HolderSetType {
      public Type() {
      }
      public <T> com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.registries.holdersets.ICustomHolderSet<T>> makeCodec(net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<T>> p0, com.mojang.serialization.Codec<net.minecraft.core.Holder<T>> p1, boolean p2) {
         return (com.mojang.serialization.MapCodec<? extends net.neoforged.neoforge.registries.holdersets.ICustomHolderSet<T>>)dev.neobridge.runtime.LateLink.stub(com.mojang.serialization.MapCodec.class, this, NotHolderSet.Type.class, "net/neoforged/neoforge/registries/holdersets/NotHolderSet$Type", "makeCodec");
      }
      public <T> net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, ? extends net.neoforged.neoforge.registries.holdersets.ICustomHolderSet<T>> makeStreamCodec(net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<T>> p0) {
         return (net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, ? extends net.neoforged.neoforge.registries.holdersets.ICustomHolderSet<T>>)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.codec.StreamCodec.class, this, NotHolderSet.Type.class, "net/neoforged/neoforge/registries/holdersets/NotHolderSet$Type", "makeStreamCodec");
      }
   }
   
   // Gerado para o 1.21.4: o NotHolderSet so declarava a forma publica e este
   // metodo abstrato do supertipo ficou por implementar.
   public boolean isBound() {
      return false;
   }
}
