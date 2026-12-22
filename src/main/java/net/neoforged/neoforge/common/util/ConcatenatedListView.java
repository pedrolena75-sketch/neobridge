package net.neoforged.neoforge.common.util;

import java.util.AbstractList;
import java.util.List;

/** Varias listas vistas como uma so, sem copiar (o CodeChickenLib junta assim os quads de cada face). */
public class ConcatenatedListView<T> extends AbstractList<T> {
   private final List<? extends List<? extends T>> lists;

   private ConcatenatedListView(List<? extends List<? extends T>> lists) {
      this.lists = lists;
   }

   @SafeVarargs
   public static <T> List<T> of(List<? extends T>... lists) {
      return of(List.of(lists));
   }

   @SuppressWarnings("unchecked")
   public static <T> List<T> of(List<? extends List<? extends T>> lists) {
      return switch (lists.size()) {
         case 0 -> List.of();
         case 1 -> (List<T>)lists.get(0);
         default -> new ConcatenatedListView<>(lists);
      };
   }

   @Override
   public T get(int index) {
      if (index >= 0) {
         for (List<? extends T> list : this.lists) {
            if (index < list.size()) {
               return list.get(index);
            }

            index -= list.size();
         }
      }

      throw new IndexOutOfBoundsException(index);
   }

   @Override
   public int size() {
      int size = 0;
      for (List<? extends T> list : this.lists) {
         size += list.size();
      }

      return size;
   }

   @Override
   public boolean isEmpty() {
      for (List<? extends T> list : this.lists) {
         if (!list.isEmpty()) {
            return false;
         }
      }

      return true;
   }
}
