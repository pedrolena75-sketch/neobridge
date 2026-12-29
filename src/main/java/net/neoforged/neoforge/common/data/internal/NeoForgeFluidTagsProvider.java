/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.data.internal;

public final class NeoForgeFluidTagsProvider extends net.minecraft.data.tags.FluidTagsProvider {
   public NeoForgeFluidTagsProvider(net.minecraft.data.PackOutput p0, java.util.concurrent.CompletableFuture<net.minecraft.core.HolderLookup.Provider> p1, net.neoforged.neoforge.common.data.ExistingFileHelper p2) {
      super((net.minecraft.data.PackOutput)null, (java.util.concurrent.CompletableFuture<net.minecraft.core.HolderLookup.Provider>)null);
   }
   public void addTags(net.minecraft.core.HolderLookup.Provider p0) {
   }
   private net.minecraft.data.tags.IntrinsicHolderTagsProvider.IntrinsicTagAppender<net.minecraft.world.level.material.Fluid> tagWithOptionalLegacy(net.minecraft.tags.TagKey<net.minecraft.world.level.material.Fluid> p0) {
      return (net.minecraft.data.tags.IntrinsicHolderTagsProvider.IntrinsicTagAppender<net.minecraft.world.level.material.Fluid>)dev.neobridge.runtime.LateLink.stub(net.minecraft.data.tags.IntrinsicHolderTagsProvider.IntrinsicTagAppender.class, this, NeoForgeFluidTagsProvider.class, "net/neoforged/neoforge/common/data/internal/NeoForgeFluidTagsProvider", "tagWithOptionalLegacy");
   }
}
