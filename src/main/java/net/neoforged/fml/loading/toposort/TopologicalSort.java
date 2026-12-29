/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.fml.loading.toposort;

import com.google.common.graph.Graph;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Queue;
import org.jetbrains.annotations.Nullable;

/**
 * Ponte do NeoBridge para o TopologicalSort do FML (que vive no repositorio FancyModLoader).
 *
 * <p>Este e o unico destes ficheiros com logica a serio: ordena mesmo. Um esboco vazio devolveria a ordem de
 * insercao e partiria em silencio a ordem dos separadores criativos e dos ouvintes de recarga -- exatamente o tipo
 * de estrago que nao da erro nenhum e so se ve no jogo.
 *
 * <p>Algoritmo de Kahn: comeca pelos nos sem arestas a entrar e vai descascando. O comparador desempata entre nos
 * prontos ao mesmo tempo, para a ordem ser estavel entre arranques, como no FML. Ciclo -> CyclePresentException.
 */
public final class TopologicalSort {
   private TopologicalSort() {}

   public static <T> List<T> topologicalSort(Graph<T> graph, @Nullable Comparator<T> comparator) {
      Map<T, Integer> porEntrar = new HashMap<>();
      for (T no : graph.nodes()) {
         porEntrar.put(no, graph.inDegree(no));
      }

      Queue<T> prontos = comparator == null ? new java.util.ArrayDeque<>() : new PriorityQueue<>(comparator);
      porEntrar.forEach((no, grau) -> {
         if (grau == 0) {
            prontos.add(no);
         }
      });

      List<T> ordenado = new ArrayList<>(graph.nodes().size());
      while (!prontos.isEmpty()) {
         T no = prontos.remove();
         ordenado.add(no);
         for (T seguinte : graph.successors(no)) {
            if (porEntrar.merge(seguinte, -1, Integer::sum) == 0) {
               prontos.add(seguinte);
            }
         }
      }

      if (ordenado.size() != graph.nodes().size()) {
         throw new CyclePresentException(java.util.Set.of(java.util.Set.copyOf(
               graph.nodes().stream().filter(n -> porEntrar.getOrDefault(n, 0) > 0).toList())));
      }
      return ordenado;
   }
}
