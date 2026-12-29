/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.extensions;

public interface ITagAppenderExtension<T> {
   public default net.minecraft.data.tags.TagsProvider.TagAppender<T> addTags(net.minecraft.tags.TagKey<T>... p0) {
      return (net.minecraft.data.tags.TagsProvider.TagAppender<T>)dev.neobridge.runtime.LateLink.stub(net.minecraft.data.tags.TagsProvider.TagAppender.class, this, ITagAppenderExtension.class, "net/neoforged/neoforge/common/extensions/ITagAppenderExtension", "addTags");
   }
   public default net.minecraft.data.tags.TagsProvider.TagAppender<T> addOptionalTag(net.minecraft.tags.TagKey<T> p0) {
      return (net.minecraft.data.tags.TagsProvider.TagAppender<T>)dev.neobridge.runtime.LateLink.stub(net.minecraft.data.tags.TagsProvider.TagAppender.class, this, ITagAppenderExtension.class, "net/neoforged/neoforge/common/extensions/ITagAppenderExtension", "addOptionalTag");
   }
   public default net.minecraft.data.tags.TagsProvider.TagAppender<T> addOptionalTags(net.minecraft.tags.TagKey<T>... p0) {
      return (net.minecraft.data.tags.TagsProvider.TagAppender<T>)dev.neobridge.runtime.LateLink.stub(net.minecraft.data.tags.TagsProvider.TagAppender.class, this, ITagAppenderExtension.class, "net/neoforged/neoforge/common/extensions/ITagAppenderExtension", "addOptionalTags");
   }
   public default net.minecraft.data.tags.TagsProvider.TagAppender<T> replace() {
      return (net.minecraft.data.tags.TagsProvider.TagAppender<T>)dev.neobridge.runtime.LateLink.stub(net.minecraft.data.tags.TagsProvider.TagAppender.class, this, ITagAppenderExtension.class, "net/neoforged/neoforge/common/extensions/ITagAppenderExtension", "replace");
   }
   public default net.minecraft.data.tags.TagsProvider.TagAppender<T> replace(boolean p0) {
      return (net.minecraft.data.tags.TagsProvider.TagAppender<T>)dev.neobridge.runtime.LateLink.stub(net.minecraft.data.tags.TagsProvider.TagAppender.class, this, ITagAppenderExtension.class, "net/neoforged/neoforge/common/extensions/ITagAppenderExtension", "replace");
   }
   public default net.minecraft.data.tags.TagsProvider.TagAppender<T> remove(net.minecraft.resources.ResourceLocation p0) {
      return (net.minecraft.data.tags.TagsProvider.TagAppender<T>)dev.neobridge.runtime.LateLink.stub(net.minecraft.data.tags.TagsProvider.TagAppender.class, this, ITagAppenderExtension.class, "net/neoforged/neoforge/common/extensions/ITagAppenderExtension", "remove");
   }
   public default net.minecraft.data.tags.TagsProvider.TagAppender<T> remove(net.minecraft.resources.ResourceLocation p0, net.minecraft.resources.ResourceLocation... p1) {
      return (net.minecraft.data.tags.TagsProvider.TagAppender<T>)dev.neobridge.runtime.LateLink.stub(net.minecraft.data.tags.TagsProvider.TagAppender.class, this, ITagAppenderExtension.class, "net/neoforged/neoforge/common/extensions/ITagAppenderExtension", "remove");
   }
   public default net.minecraft.data.tags.TagsProvider.TagAppender<T> remove(net.minecraft.resources.ResourceKey<T> p0) {
      return (net.minecraft.data.tags.TagsProvider.TagAppender<T>)dev.neobridge.runtime.LateLink.stub(net.minecraft.data.tags.TagsProvider.TagAppender.class, this, ITagAppenderExtension.class, "net/neoforged/neoforge/common/extensions/ITagAppenderExtension", "remove");
   }
   public default net.minecraft.data.tags.TagsProvider.TagAppender<T> remove(net.minecraft.resources.ResourceKey<T> p0, net.minecraft.resources.ResourceKey<T>... p1) {
      return (net.minecraft.data.tags.TagsProvider.TagAppender<T>)dev.neobridge.runtime.LateLink.stub(net.minecraft.data.tags.TagsProvider.TagAppender.class, this, ITagAppenderExtension.class, "net/neoforged/neoforge/common/extensions/ITagAppenderExtension", "remove");
   }
   public default net.minecraft.data.tags.TagsProvider.TagAppender<T> remove(net.minecraft.tags.TagKey<T> p0) {
      return (net.minecraft.data.tags.TagsProvider.TagAppender<T>)dev.neobridge.runtime.LateLink.stub(net.minecraft.data.tags.TagsProvider.TagAppender.class, this, ITagAppenderExtension.class, "net/neoforged/neoforge/common/extensions/ITagAppenderExtension", "remove");
   }
   public default net.minecraft.data.tags.TagsProvider.TagAppender<T> remove(net.minecraft.tags.TagKey<T> p0, net.minecraft.tags.TagKey<T>... p1) {
      return (net.minecraft.data.tags.TagsProvider.TagAppender<T>)dev.neobridge.runtime.LateLink.stub(net.minecraft.data.tags.TagsProvider.TagAppender.class, this, ITagAppenderExtension.class, "net/neoforged/neoforge/common/extensions/ITagAppenderExtension", "remove");
   }
}
