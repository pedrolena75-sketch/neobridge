/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.client;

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
}
