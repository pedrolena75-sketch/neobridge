package net.neoforged.neoforge.common.util;

import it.unimi.dsi.fastutil.Hash;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenCustomHashMap;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Objects;
import java.util.function.BiPredicate;
import net.neoforged.neoforge.common.util.strategy.BasicStrategy;

/** Mapa com ordem, em que se pode inserir no inicio, ou antes e depois de outra chave. */
public class MutableHashedLinkedMap<K, V> implements Iterable<Map.Entry<K, V>> {
   private final Hash.Strategy<? super K> strategy;
   private final Map<K, MutableHashedLinkedMap.Entry<K, V>> entries;
   private final MutableHashedLinkedMap.MergeFunction<K, V> merge;
   private final BiPredicate<K, V> insertTest;
   private MutableHashedLinkedMap.Entry<K, V> head;
   private MutableHashedLinkedMap.Entry<K, V> last;
   private transient int changes;

   public MutableHashedLinkedMap() {
      this(BasicStrategy.BASIC);
   }

   public MutableHashedLinkedMap(Hash.Strategy<? super K> strategy) {
      this(strategy, (key, left, right) -> right);
   }

   public MutableHashedLinkedMap(Hash.Strategy<? super K> strategy, MutableHashedLinkedMap.MergeFunction<K, V> merge) {
      this(strategy, merge, (key, value) -> true);
   }

   public MutableHashedLinkedMap(Hash.Strategy<? super K> strategy, BiPredicate<K, V> insertTest) {
      this(strategy, (key, left, right) -> right, insertTest);
   }

   public MutableHashedLinkedMap(Hash.Strategy<? super K> strategy, MutableHashedLinkedMap.MergeFunction<K, V> merge, BiPredicate<K, V> insertTest) {
      this.strategy = strategy;
      this.entries = new Object2ObjectOpenCustomHashMap<>(strategy);
      this.merge = merge;
      this.insertTest = insertTest;
   }

   /** Junta no fim, ou combina com o valor que ja la esta sem mudar de sitio. */
   public V put(K key, V value) {
      if (!this.insertTest.test(key, value)) {
         return null;
      }
      MutableHashedLinkedMap.Entry<K, V> old = this.entries.get(key);
      if (old != null) {
         V previous = old.value;
         old.value = this.merge.apply(key, previous, value);
         return previous;
      }
      this.link(this.last, new MutableHashedLinkedMap.Entry<>(key, value), null);
      return null;
   }

   public boolean contains(K key) {
      return this.entries.containsKey(key);
   }

   public boolean isEmpty() {
      return this.entries.isEmpty();
   }

   public V remove(K key) {
      MutableHashedLinkedMap.Entry<K, V> entry = this.entries.get(key);
      if (entry == null) {
         return null;
      }
      this.unlink(entry);
      return entry.value;
   }

   public V get(K key) {
      MutableHashedLinkedMap.Entry<K, V> entry = this.entries.get(key);
      return entry == null ? null : entry.value;
   }

   @Override
   public Iterator<Map.Entry<K, V>> iterator() {
      return new Iterator<>() {
         private MutableHashedLinkedMap.Entry<K, V> current;
         private MutableHashedLinkedMap.Entry<K, V> next = MutableHashedLinkedMap.this.head;
         private int expected = MutableHashedLinkedMap.this.changes;

         @Override
         public boolean hasNext() {
            return this.next != null;
         }

         @Override
         public Map.Entry<K, V> next() {
            this.check();
            if (this.next == null) {
               throw new NoSuchElementException();
            }
            this.current = this.next;
            this.next = this.next.next;
            return this.current;
         }

         @Override
         public void remove() {
            this.check();
            if (this.current == null) {
               throw new IllegalStateException();
            }
            MutableHashedLinkedMap.this.unlink(this.current);
            this.current = null;
            this.expected = MutableHashedLinkedMap.this.changes;
         }

         private void check() {
            if (this.expected != MutableHashedLinkedMap.this.changes) {
               throw new ConcurrentModificationException();
            }
         }
      };
   }

   public V putFirst(K key, V value) {
      return this.head == null ? this.put(key, value) : this.insert(key, value, null, this.head);
   }

   public V putAfter(K after, K key, V value) {
      MutableHashedLinkedMap.Entry<K, V> target = this.entries.get(after);
      return target == null ? this.put(key, value) : this.insert(key, value, target, target.next);
   }

   public V putBefore(K before, K key, V value) {
      MutableHashedLinkedMap.Entry<K, V> target = this.entries.get(before);
      return target == null ? this.put(key, value) : this.insert(key, value, target.previous, target);
   }

   private V insert(K key, V value, MutableHashedLinkedMap.Entry<K, V> previous, MutableHashedLinkedMap.Entry<K, V> next) {
      if (!this.insertTest.test(key, value)) {
         return null;
      }
      MutableHashedLinkedMap.Entry<K, V> old = this.entries.get(key);
      V oldValue = null;
      if (old != null) {
         oldValue = old.value;
         value = this.merge.apply(key, oldValue, value);
         if (old == previous || old == next) {
            old.value = value;
            return oldValue;
         }
         this.unlink(old);
      }
      this.link(previous, new MutableHashedLinkedMap.Entry<>(key, value), next);
      return oldValue;
   }

   private void link(MutableHashedLinkedMap.Entry<K, V> previous, MutableHashedLinkedMap.Entry<K, V> entry, MutableHashedLinkedMap.Entry<K, V> next) {
      entry.previous = previous;
      entry.next = next;
      if (previous == null) {
         this.head = entry;
      } else {
         previous.next = entry;
      }
      if (next == null) {
         this.last = entry;
      } else {
         next.previous = entry;
      }
      this.entries.put(entry.key, entry);
      this.changes++;
   }

   private void unlink(MutableHashedLinkedMap.Entry<K, V> entry) {
      if (entry.previous == null) {
         this.head = entry.next;
      } else {
         entry.previous.next = entry.next;
      }
      if (entry.next == null) {
         this.last = entry.previous;
      } else {
         entry.next.previous = entry.previous;
      }
      this.entries.remove(entry.key);
      this.changes++;
   }

   private static class Entry<K, V> implements Map.Entry<K, V> {
      private final K key;
      private V value;
      private MutableHashedLinkedMap.Entry<K, V> previous;
      private MutableHashedLinkedMap.Entry<K, V> next;

      private Entry(K key, V value) {
         this.key = key;
         this.value = value;
      }

      @Override
      public K getKey() {
         return this.key;
      }

      @Override
      public V getValue() {
         return this.value;
      }

      @Override
      public V setValue(V value) {
         V old = this.value;
         this.value = value;
         return old;
      }

      @Override
      public String toString() {
         return this.key + "=" + this.value;
      }

      @Override
      public boolean equals(Object obj) {
         return obj instanceof Map.Entry<?, ?> other && Objects.equals(this.key, other.getKey()) && Objects.equals(this.value, other.getValue());
      }

      @Override
      public int hashCode() {
         return Objects.hashCode(this.key) ^ Objects.hashCode(this.value);
      }
   }

   public interface MergeFunction<Key, Value> {
      Value apply(Key key, Value left, Value right);
   }
}
