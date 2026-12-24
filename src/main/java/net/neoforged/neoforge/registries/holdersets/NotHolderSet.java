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
      return null;
   }
   public net.minecraft.core.HolderSet<T> value() {
      return null;
   }
   public net.neoforged.neoforge.registries.holdersets.HolderSetType type() {
      return null;
   }
   public void addInvalidationListener(java.lang.Runnable p0) {
   }
   public java.util.Iterator<net.minecraft.core.Holder<T>> iterator() {
      return null;
   }
   public java.util.stream.Stream<net.minecraft.core.Holder<T>> stream() {
      return null;
   }
   public int size() {
      return 0;
   }
   public com.mojang.datafixers.util.Either<net.minecraft.tags.TagKey<T>, java.util.List<net.minecraft.core.Holder<T>>> unwrap() {
      return null;
   }
   public java.util.Optional<net.minecraft.core.Holder<T>> getRandomElement(net.minecraft.util.RandomSource p0) {
      return null;
   }
   public net.minecraft.core.Holder<T> get(int p0) {
      return null;
   }
   public boolean contains(net.minecraft.core.Holder<T> p0) {
      return false;
   }
   public boolean canSerializeIn(net.minecraft.core.HolderOwner<T> p0) {
      return false;
   }
   public java.util.Optional<net.minecraft.tags.TagKey<T>> unwrapKey() {
      return null;
   }
   public java.lang.String toString() {
      return null;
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
         return null;
      }
      public <T> net.minecraft.network.codec.StreamCodec<net.minecraft.network.RegistryFriendlyByteBuf, ? extends net.neoforged.neoforge.registries.holdersets.ICustomHolderSet<T>> makeStreamCodec(net.minecraft.resources.ResourceKey<? extends net.minecraft.core.Registry<T>> p0) {
         return null;
      }
   }
}
