package net.neoforged.neoforge.common.util;

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

/** Emparelhamento entradas x ingredientes (receitas sem forma); devolve o indice da entrada por ingrediente ou null. */
public final class RecipeMatcher {
   private RecipeMatcher() {
   }

   public static <T> int[] findMatches(List<T> inputs, List<? extends Predicate<T>> tests) {
      int elements = inputs.size();
      if (elements != tests.size()) {
         return null;
      }

      int[] ret = new int[elements];
      Arrays.fill(ret, -1);
      int[] inputMatch = new int[elements];
      Arrays.fill(inputMatch, -1);

      for (int test = 0; test < elements; test++) {
         if (!augment(test, inputs, tests, ret, inputMatch, new boolean[elements])) {
            return null;
         }
      }

      return ret;
   }

   private static <T> boolean augment(int test, List<T> inputs, List<? extends Predicate<T>> tests, int[] testToInput, int[] inputToTest, boolean[] seen) {
      for (int input = 0; input < inputs.size(); input++) {
         if (!seen[input] && tests.get(test).test(inputs.get(input))) {
            seen[input] = true;
            if (inputToTest[input] < 0 || augment(inputToTest[input], inputs, tests, testToInput, inputToTest, seen)) {
               inputToTest[input] = test;
               testToInput[test] = input;
               return true;
            }
         }
      }

      return false;
   }
}
