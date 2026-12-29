/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.client;

import java.util.Arrays;
import java.util.BitSet;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import net.minecraft.client.renderer.RenderType;

public final class ChunkRenderTypeSet implements Iterable<RenderType> {
   private static final ChunkRenderTypeSet NONE = new ChunkRenderTypeSet(Set.of());
   private static final ChunkRenderTypeSet ALL = new ChunkRenderTypeSet(new LinkedHashSet<>(RenderType.chunkBufferLayers()));
   private final Set<RenderType> types;

   private ChunkRenderTypeSet(Set<RenderType> types) {
      this.types = types;
   }

   public static ChunkRenderTypeSet none() {
      return NONE;
   }

   public static ChunkRenderTypeSet all() {
      return ALL;
   }

   public static ChunkRenderTypeSet of(RenderType... renderTypes) {
      return of(List.of(renderTypes));
   }

   public static ChunkRenderTypeSet of(Collection<RenderType> renderTypes) {
      return renderTypes.isEmpty() ? NONE : new ChunkRenderTypeSet(new LinkedHashSet<>(renderTypes));
   }

   public static ChunkRenderTypeSet union(ChunkRenderTypeSet... sets) {
      List<RenderType> all = new ArrayList<>();
      for (ChunkRenderTypeSet s : sets) {
         all.addAll(s.types);
      }

      return of(all);
   }

   public static ChunkRenderTypeSet union(Collection<ChunkRenderTypeSet> sets) {
      return union(sets.toArray(ChunkRenderTypeSet[]::new));
   }

   public boolean isEmpty() {
      return this.types.isEmpty();
   }

   public boolean contains(RenderType renderType) {
      return this.types.contains(renderType);
   }

   public List<RenderType> asList() {
      return List.copyOf(this.types);
   }

   @Override
   public Iterator<RenderType> iterator() {
      return Collections.unmodifiableSet(this.types).iterator();
   }

    public static ChunkRenderTypeSet intersection(ChunkRenderTypeSet... sets) {
        return intersection(Arrays.asList(sets));
    }

    public static ChunkRenderTypeSet intersection(Collection<ChunkRenderTypeSet> sets) {
        if (sets.isEmpty())
            return all();
        return intersection((Iterable<ChunkRenderTypeSet>) sets);
    }

   public static ChunkRenderTypeSet union(Iterable<ChunkRenderTypeSet> sets) {
      List<RenderType> all = new ArrayList<>();
      sets.forEach(s -> all.addAll(s.types));
      return of(all);
   }

   public static ChunkRenderTypeSet intersection(Iterable<ChunkRenderTypeSet> sets) {
      Set<RenderType> common = new LinkedHashSet<>(ALL.types);
      sets.forEach(s -> common.retainAll(s.types));
      return of(common);
   }
}
