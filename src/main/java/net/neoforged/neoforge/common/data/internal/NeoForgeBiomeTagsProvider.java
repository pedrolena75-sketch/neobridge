/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.data.internal;

public final class NeoForgeBiomeTagsProvider extends net.minecraft.data.tags.BiomeTagsProvider {
   public NeoForgeBiomeTagsProvider(net.minecraft.data.PackOutput p0, java.util.concurrent.CompletableFuture<net.minecraft.core.HolderLookup.Provider> p1, net.neoforged.neoforge.common.data.ExistingFileHelper p2) {
      super((net.minecraft.data.PackOutput)null, (java.util.concurrent.CompletableFuture<net.minecraft.core.HolderLookup.Provider>)null);
   }
   protected void addTags(net.minecraft.core.HolderLookup.Provider p0) {
   }
   private void tag(net.minecraft.resources.ResourceKey<net.minecraft.world.level.biome.Biome> p0, net.minecraft.tags.TagKey<net.minecraft.world.level.biome.Biome>... p1) {
   }
   private net.minecraft.data.tags.TagsProvider.TagAppender<net.minecraft.world.level.biome.Biome> tagWithOptionalLegacy(net.minecraft.tags.TagKey<net.minecraft.world.level.biome.Biome> p0) {
      return (net.minecraft.data.tags.TagsProvider.TagAppender<net.minecraft.world.level.biome.Biome>)dev.neobridge.runtime.LateLink.stub(net.minecraft.data.tags.TagsProvider.TagAppender.class, this, NeoForgeBiomeTagsProvider.class, "net/neoforged/neoforge/common/data/internal/NeoForgeBiomeTagsProvider", "tagWithOptionalLegacy");
   }
   public java.lang.String getName() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, NeoForgeBiomeTagsProvider.class, "net/neoforged/neoforge/common/data/internal/NeoForgeBiomeTagsProvider", "getName");
   }
}
