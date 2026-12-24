package net.neoforged.neoforge.registries.holdersets;

public abstract class CompositeHolderSet<T> implements net.neoforged.neoforge.registries.holdersets.ICustomHolderSet<T> {
   private java.util.List<java.lang.Runnable> owners;
   private java.util.List<net.minecraft.core.HolderSet<T>> components;
   private java.util.Set<net.minecraft.core.Holder<T>> set;
   private java.util.List<net.minecraft.core.Holder<T>> list;
   public CompositeHolderSet(java.util.List<net.minecraft.core.HolderSet<T>> p0) {
      this.owners = null;
      this.components = p0;
   }
   protected abstract java.util.Set<net.minecraft.core.Holder<T>> createSet();
   public java.util.List<net.minecraft.core.HolderSet<T>> getComponents() {
      return this.components;
   }
   public java.util.Set<net.minecraft.core.Holder<T>> getSet() {
      return this.set;
   }
   public java.util.List<net.minecraft.core.Holder<T>> getList() {
      return this.list;
   }
   public void addInvalidationListener(java.lang.Runnable p0) {
   }
   private void invalidate() {
   }
   public java.util.stream.Stream<net.minecraft.core.Holder<T>> stream() {
      return (java.util.stream.Stream<net.minecraft.core.Holder<T>>)dev.neobridge.runtime.LateLink.stub(java.util.stream.Stream.class, this, CompositeHolderSet.class, "net/neoforged/neoforge/registries/holdersets/CompositeHolderSet", "stream");
   }
   public int size() {
      return 0;
   }
   public com.mojang.datafixers.util.Either<net.minecraft.tags.TagKey<T>, java.util.List<net.minecraft.core.Holder<T>>> unwrap() {
      return (com.mojang.datafixers.util.Either<net.minecraft.tags.TagKey<T>, java.util.List<net.minecraft.core.Holder<T>>>)dev.neobridge.runtime.LateLink.stub(com.mojang.datafixers.util.Either.class, this, CompositeHolderSet.class, "net/neoforged/neoforge/registries/holdersets/CompositeHolderSet", "unwrap");
   }
   public java.util.Optional<net.minecraft.core.Holder<T>> getRandomElement(net.minecraft.util.RandomSource p0) {
      return (java.util.Optional<net.minecraft.core.Holder<T>>)dev.neobridge.runtime.LateLink.stub(java.util.Optional.class, this, CompositeHolderSet.class, "net/neoforged/neoforge/registries/holdersets/CompositeHolderSet", "getRandomElement");
   }
   public net.minecraft.core.Holder<T> get(int p0) {
      return (net.minecraft.core.Holder<T>)dev.neobridge.runtime.LateLink.stub(net.minecraft.core.Holder.class, this, CompositeHolderSet.class, "net/neoforged/neoforge/registries/holdersets/CompositeHolderSet", "get");
   }
   public boolean contains(net.minecraft.core.Holder<T> p0) {
      return false;
   }
   public boolean canSerializeIn(net.minecraft.core.HolderOwner<T> p0) {
      return false;
   }
   public java.util.Optional<net.minecraft.tags.TagKey<T>> unwrapKey() {
      return (java.util.Optional<net.minecraft.tags.TagKey<T>>)dev.neobridge.runtime.LateLink.stub(java.util.Optional.class, this, CompositeHolderSet.class, "net/neoforged/neoforge/registries/holdersets/CompositeHolderSet", "unwrapKey");
   }
   public java.util.Iterator<net.minecraft.core.Holder<T>> iterator() {
      return (java.util.Iterator<net.minecraft.core.Holder<T>>)dev.neobridge.runtime.LateLink.stub(java.util.Iterator.class, this, CompositeHolderSet.class, "net/neoforged/neoforge/registries/holdersets/CompositeHolderSet", "iterator");
   }
   public java.util.List<net.minecraft.core.HolderSet<T>> homogenize() {
      return (java.util.List<net.minecraft.core.HolderSet<T>>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, this, CompositeHolderSet.class, "net/neoforged/neoforge/registries/holdersets/CompositeHolderSet", "homogenize");
   }
   public boolean isHomogenous() {
      return false;
   }
}
