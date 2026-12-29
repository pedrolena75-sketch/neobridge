/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.data.internal;

public final class NeoForgeBlockTagsProvider extends net.neoforged.neoforge.common.data.BlockTagsProvider {
   public NeoForgeBlockTagsProvider(net.minecraft.data.PackOutput p0, java.util.concurrent.CompletableFuture<net.minecraft.core.HolderLookup.Provider> p1, net.neoforged.neoforge.common.data.ExistingFileHelper p2) {
      super((net.minecraft.data.PackOutput)null, (java.util.concurrent.CompletableFuture<net.minecraft.core.HolderLookup.Provider>)null, (java.lang.String)null, (net.neoforged.neoforge.common.data.ExistingFileHelper)null);
   }
   public void addTags(net.minecraft.core.HolderLookup.Provider p0) {
   }
   private net.minecraft.data.tags.IntrinsicHolderTagsProvider.IntrinsicTagAppender<net.minecraft.world.level.block.Block> tagWithOptionalLegacy(net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> p0) {
      return (net.minecraft.data.tags.IntrinsicHolderTagsProvider.IntrinsicTagAppender<net.minecraft.world.level.block.Block>)dev.neobridge.runtime.LateLink.stub(net.minecraft.data.tags.IntrinsicHolderTagsProvider.IntrinsicTagAppender.class, this, NeoForgeBlockTagsProvider.class, "net/neoforged/neoforge/common/data/internal/NeoForgeBlockTagsProvider", "tagWithOptionalLegacy");
   }
   private void addColored(net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> p0, java.lang.String p1) {
   }
   private void addColoredTags(java.util.function.Consumer<net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block>> p0, net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> p1) {
   }
   private net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getForgeTag(java.lang.String p0) {
      return (net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block>)dev.neobridge.runtime.LateLink.stub(net.minecraft.tags.TagKey.class, this, NeoForgeBlockTagsProvider.class, "net/neoforged/neoforge/common/data/internal/NeoForgeBlockTagsProvider", "getForgeTag");
   }
}
