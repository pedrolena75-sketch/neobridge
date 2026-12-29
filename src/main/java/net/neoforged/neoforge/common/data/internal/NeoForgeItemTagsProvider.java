/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.data.internal;

public final class NeoForgeItemTagsProvider extends net.minecraft.data.tags.ItemTagsProvider {
   public NeoForgeItemTagsProvider(net.minecraft.data.PackOutput p0, java.util.concurrent.CompletableFuture<net.minecraft.core.HolderLookup.Provider> p1, java.util.concurrent.CompletableFuture<net.minecraft.data.tags.TagsProvider.TagLookup<net.minecraft.world.level.block.Block>> p2, net.neoforged.neoforge.common.data.ExistingFileHelper p3) {
      super((net.minecraft.data.PackOutput)null, (java.util.concurrent.CompletableFuture<net.minecraft.core.HolderLookup.Provider>)null, (java.util.concurrent.CompletableFuture<net.minecraft.data.tags.TagsProvider.TagLookup<net.minecraft.world.level.block.Block>>)null);
   }
   public void addTags(net.minecraft.core.HolderLookup.Provider p0) {
   }
   private net.minecraft.data.tags.IntrinsicHolderTagsProvider.IntrinsicTagAppender<net.minecraft.world.item.Item> tagWithOptionalLegacy(net.minecraft.tags.TagKey<net.minecraft.world.item.Item> p0) {
      return (net.minecraft.data.tags.IntrinsicHolderTagsProvider.IntrinsicTagAppender<net.minecraft.world.item.Item>)dev.neobridge.runtime.LateLink.stub(net.minecraft.data.tags.IntrinsicHolderTagsProvider.IntrinsicTagAppender.class, this, NeoForgeItemTagsProvider.class, "net/neoforged/neoforge/common/data/internal/NeoForgeItemTagsProvider", "tagWithOptionalLegacy");
   }
   private void tagColoredWithOptionalLegacy(net.minecraft.tags.TagKey<net.minecraft.world.item.Item> p0) {
   }
   private void addColored(net.minecraft.tags.TagKey<net.minecraft.world.item.Item> p0, java.lang.String p1) {
   }
   private void addColoredTags(java.util.function.Consumer<net.minecraft.tags.TagKey<net.minecraft.world.item.Item>> p0, net.minecraft.tags.TagKey<net.minecraft.world.item.Item> p1) {
   }
   private net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block> getForgeBlockTag(java.lang.String p0) {
      return (net.minecraft.tags.TagKey<net.minecraft.world.level.block.Block>)dev.neobridge.runtime.LateLink.stub(net.minecraft.tags.TagKey.class, this, NeoForgeItemTagsProvider.class, "net/neoforged/neoforge/common/data/internal/NeoForgeItemTagsProvider", "getForgeBlockTag");
   }
   private net.minecraft.tags.TagKey<net.minecraft.world.item.Item> getForgeItemTag(java.lang.String p0) {
      return (net.minecraft.tags.TagKey<net.minecraft.world.item.Item>)dev.neobridge.runtime.LateLink.stub(net.minecraft.tags.TagKey.class, this, NeoForgeItemTagsProvider.class, "net/neoforged/neoforge/common/data/internal/NeoForgeItemTagsProvider", "getForgeItemTag");
   }
   public java.lang.String getName() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, NeoForgeItemTagsProvider.class, "net/neoforged/neoforge/common/data/internal/NeoForgeItemTagsProvider", "getName");
   }
}
