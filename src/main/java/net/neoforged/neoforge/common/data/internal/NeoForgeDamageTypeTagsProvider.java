/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.data.internal;

public final class NeoForgeDamageTypeTagsProvider extends net.minecraft.data.tags.DamageTypeTagsProvider {
   private java.util.Map<net.minecraft.resources.ResourceLocation, net.minecraft.tags.TagBuilder> vanillaBuilders;
   private boolean inVanilla;
   public NeoForgeDamageTypeTagsProvider(net.minecraft.data.PackOutput p0, java.util.concurrent.CompletableFuture<net.minecraft.core.HolderLookup.Provider> p1, net.neoforged.neoforge.common.data.ExistingFileHelper p2) {
      super((net.minecraft.data.PackOutput)null, (java.util.concurrent.CompletableFuture<net.minecraft.core.HolderLookup.Provider>)null);
      this.vanillaBuilders = null;
   }
   protected net.minecraft.data.tags.TagsProvider.TagAppender<net.minecraft.world.damagesource.DamageType> tag(net.minecraft.tags.TagKey<net.minecraft.world.damagesource.DamageType> p0) {
      return (net.minecraft.data.tags.TagsProvider.TagAppender<net.minecraft.world.damagesource.DamageType>)dev.neobridge.runtime.LateLink.stub(net.minecraft.data.tags.TagsProvider.TagAppender.class, this, NeoForgeDamageTypeTagsProvider.class, "net/neoforged/neoforge/common/data/internal/NeoForgeDamageTypeTagsProvider", "tag");
   }
   protected void addTags(net.minecraft.core.HolderLookup.Provider p0) {
   }
   private net.minecraft.data.tags.TagsProvider.TagAppender<net.minecraft.world.damagesource.DamageType> addAsVanilla(net.minecraft.resources.ResourceKey<net.minecraft.world.damagesource.DamageType> p0) {
      return (net.minecraft.data.tags.TagsProvider.TagAppender<net.minecraft.world.damagesource.DamageType>)dev.neobridge.runtime.LateLink.stub(net.minecraft.data.tags.TagsProvider.TagAppender.class, this, NeoForgeDamageTypeTagsProvider.class, "net/neoforged/neoforge/common/data/internal/NeoForgeDamageTypeTagsProvider", "addAsVanilla");
   }
   private void tag(net.minecraft.resources.ResourceKey<net.minecraft.world.damagesource.DamageType> p0, net.minecraft.tags.TagKey<net.minecraft.world.damagesource.DamageType>... p1) {
   }
   private net.minecraft.data.tags.TagsProvider.TagAppender<net.minecraft.world.damagesource.DamageType> tagWithOptionalLegacy(net.minecraft.tags.TagKey<net.minecraft.world.damagesource.DamageType> p0) {
      return (net.minecraft.data.tags.TagsProvider.TagAppender<net.minecraft.world.damagesource.DamageType>)dev.neobridge.runtime.LateLink.stub(net.minecraft.data.tags.TagsProvider.TagAppender.class, this, NeoForgeDamageTypeTagsProvider.class, "net/neoforged/neoforge/common/data/internal/NeoForgeDamageTypeTagsProvider", "tagWithOptionalLegacy");
   }
   public java.lang.String getName() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, NeoForgeDamageTypeTagsProvider.class, "net/neoforged/neoforge/common/data/internal/NeoForgeDamageTypeTagsProvider", "getName");
   }
}
