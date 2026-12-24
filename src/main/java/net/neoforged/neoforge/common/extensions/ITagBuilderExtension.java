package net.neoforged.neoforge.common.extensions;

public interface ITagBuilderExtension {
   public default net.minecraft.tags.TagBuilder getRawBuilder() {
      return null;
   }
   public default net.minecraft.tags.TagBuilder remove(net.minecraft.tags.TagEntry p0, java.lang.String p1) {
      return null;
   }
   public default net.minecraft.tags.TagBuilder removeElement(net.minecraft.resources.ResourceLocation p0, java.lang.String p1) {
      return null;
   }
   public default net.minecraft.tags.TagBuilder removeElement(net.minecraft.resources.ResourceLocation p0) {
      return null;
   }
   public default net.minecraft.tags.TagBuilder removeTag(net.minecraft.resources.ResourceLocation p0, java.lang.String p1) {
      return null;
   }
   public default net.minecraft.tags.TagBuilder removeTag(net.minecraft.resources.ResourceLocation p0) {
      return null;
   }
}
