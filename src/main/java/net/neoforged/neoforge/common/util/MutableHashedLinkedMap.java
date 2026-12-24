package net.neoforged.neoforge.common.util;

public class MutableHashedLinkedMap<K, V> implements java.lang.Iterable<java.util.Map.Entry<K, V>> {
   private it.unimi.dsi.fastutil.Hash.Strategy<? super K> strategy;
   private java.util.Map<K, net.neoforged.neoforge.common.util.MutableHashedLinkedMap.Entry> entries;
   private net.neoforged.neoforge.common.util.MutableHashedLinkedMap.MergeFunction<K, V> merge;
   private java.util.function.BiPredicate<K, V> insertTest;
   private net.neoforged.neoforge.common.util.MutableHashedLinkedMap.Entry head;
   private net.neoforged.neoforge.common.util.MutableHashedLinkedMap.Entry last;
   private transient int changes;
   public MutableHashedLinkedMap() {
      this.strategy = null;
      this.entries = null;
      this.merge = null;
      this.insertTest = null;
   }
   public MutableHashedLinkedMap(it.unimi.dsi.fastutil.Hash.Strategy<? super K> p0) {
      this.strategy = p0;
      this.entries = null;
      this.merge = null;
      this.insertTest = null;
   }
   public MutableHashedLinkedMap(it.unimi.dsi.fastutil.Hash.Strategy<? super K> p0, net.neoforged.neoforge.common.util.MutableHashedLinkedMap.MergeFunction<K, V> p1) {
      this.strategy = p0;
      this.entries = null;
      this.merge = p1;
      this.insertTest = null;
   }
   public MutableHashedLinkedMap(it.unimi.dsi.fastutil.Hash.Strategy<? super K> p0, java.util.function.BiPredicate<K, V> p1) {
      this.strategy = p0;
      this.entries = null;
      this.merge = null;
      this.insertTest = p1;
   }
   public MutableHashedLinkedMap(it.unimi.dsi.fastutil.Hash.Strategy<? super K> p0, net.neoforged.neoforge.common.util.MutableHashedLinkedMap.MergeFunction<K, V> p1, java.util.function.BiPredicate<K, V> p2) {
      this.strategy = p0;
      this.entries = null;
      this.merge = p1;
      this.insertTest = p2;
   }
   public V put(K p0, V p1) {
      return (V)dev.neobridge.runtime.LateLink.stub(Object.class, this, MutableHashedLinkedMap.class, "net/neoforged/neoforge/common/util/MutableHashedLinkedMap", "put");
   }
   public boolean contains(K p0) {
      return false;
   }
   public boolean isEmpty() {
      return false;
   }
   public V remove(K p0) {
      return (V)dev.neobridge.runtime.LateLink.stub(Object.class, this, MutableHashedLinkedMap.class, "net/neoforged/neoforge/common/util/MutableHashedLinkedMap", "remove");
   }
   public V get(K p0) {
      return (V)dev.neobridge.runtime.LateLink.stub(Object.class, this, MutableHashedLinkedMap.class, "net/neoforged/neoforge/common/util/MutableHashedLinkedMap", "get");
   }
   public java.util.Iterator<java.util.Map.Entry<K, V>> iterator() {
      return (java.util.Iterator<java.util.Map.Entry<K, V>>)dev.neobridge.runtime.LateLink.stub(java.util.Iterator.class, this, MutableHashedLinkedMap.class, "net/neoforged/neoforge/common/util/MutableHashedLinkedMap", "iterator");
   }
   public V putFirst(K p0, V p1) {
      return (V)dev.neobridge.runtime.LateLink.stub(Object.class, this, MutableHashedLinkedMap.class, "net/neoforged/neoforge/common/util/MutableHashedLinkedMap", "putFirst");
   }
   public V putAfter(K p0, K p1, V p2) {
      return (V)dev.neobridge.runtime.LateLink.stub(Object.class, this, MutableHashedLinkedMap.class, "net/neoforged/neoforge/common/util/MutableHashedLinkedMap", "putAfter");
   }
   public V putBefore(K p0, K p1, V p2) {
      return (V)dev.neobridge.runtime.LateLink.stub(Object.class, this, MutableHashedLinkedMap.class, "net/neoforged/neoforge/common/util/MutableHashedLinkedMap", "putBefore");
   }
   private void remove(net.neoforged.neoforge.common.util.MutableHashedLinkedMap.Entry p0) {
   }

   static class Entry<K, V> implements java.util.Map.Entry<K, V> {
      private K key;
      private V value;
      private net.neoforged.neoforge.common.util.MutableHashedLinkedMap.Entry previous;
      private net.neoforged.neoforge.common.util.MutableHashedLinkedMap.Entry next;
      private Entry(K p0, V p1) {
         this.key = p0;
      }
      public K getKey() {
         return this.key;
      }
      public V getValue() {
         return this.value;
      }
      public V setValue(V p0) {
         V antigo = this.value; this.value = p0; return antigo;
      }
      public java.lang.String toString() {
         return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, MutableHashedLinkedMap.Entry.class, "net/neoforged/neoforge/common/util/MutableHashedLinkedMap$Entry", "toString");
      }
      public boolean equals(java.lang.Object p0) {
         return false;
      }
      public int hashCode() {
         return 0;
      }
   }

   public interface MergeFunction<Key, Value> {
      public abstract Value apply(Key p0, Value p1, Value p2);
   }
}
