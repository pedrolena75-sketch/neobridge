package net.neoforged.neoforge.common.extensions;

public interface ITagAppenderExtension<T> {
   public default net.minecraft.data.tags.TagsProvider.TagAppender<T> addTags(net.minecraft.tags.TagKey<T>... p0) {
      return null;
   }
   public default net.minecraft.data.tags.TagsProvider.TagAppender<T> addOptionalTag(net.minecraft.tags.TagKey<T> p0) {
      return null;
   }
   public default net.minecraft.data.tags.TagsProvider.TagAppender<T> addOptionalTags(net.minecraft.tags.TagKey<T>... p0) {
      return null;
   }
   public default net.minecraft.data.tags.TagsProvider.TagAppender<T> replace() {
      return null;
   }
   public default net.minecraft.data.tags.TagsProvider.TagAppender<T> replace(boolean p0) {
      return null;
   }
   public default net.minecraft.data.tags.TagsProvider.TagAppender<T> remove(net.minecraft.resources.ResourceLocation p0) {
      return null;
   }
   public default net.minecraft.data.tags.TagsProvider.TagAppender<T> remove(net.minecraft.resources.ResourceLocation p0, net.minecraft.resources.ResourceLocation... p1) {
      return null;
   }
   public default net.minecraft.data.tags.TagsProvider.TagAppender<T> remove(net.minecraft.resources.ResourceKey<T> p0) {
      return null;
   }
   public default net.minecraft.data.tags.TagsProvider.TagAppender<T> remove(net.minecraft.resources.ResourceKey<T> p0, net.minecraft.resources.ResourceKey<T>... p1) {
      return null;
   }
   public default net.minecraft.data.tags.TagsProvider.TagAppender<T> remove(net.minecraft.tags.TagKey<T> p0) {
      return null;
   }
   public default net.minecraft.data.tags.TagsProvider.TagAppender<T> remove(net.minecraft.tags.TagKey<T> p0, net.minecraft.tags.TagKey<T>... p1) {
      return null;
   }
}
