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
   public java.util.Iterator<net.minecraft.core.Holder<T>> iterator() {
      return null;
   }
   public java.util.List<net.minecraft.core.HolderSet<T>> homogenize() {
      return null;
   }
   public boolean isHomogenous() {
      return false;
   }
}
