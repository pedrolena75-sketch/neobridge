package net.neoforged.neoforge.common.extensions;

public interface ITagBuilderExtension {
   public default net.minecraft.tags.TagBuilder getRawBuilder() {
      return (net.minecraft.tags.TagBuilder)dev.neobridge.runtime.LateLink.stub(net.minecraft.tags.TagBuilder.class, this, ITagBuilderExtension.class, "net/neoforged/neoforge/common/extensions/ITagBuilderExtension", "getRawBuilder");
   }
   public default net.minecraft.tags.TagBuilder remove(net.minecraft.tags.TagEntry p0, java.lang.String p1) {
      return (net.minecraft.tags.TagBuilder)dev.neobridge.runtime.LateLink.stub(net.minecraft.tags.TagBuilder.class, this, ITagBuilderExtension.class, "net/neoforged/neoforge/common/extensions/ITagBuilderExtension", "remove");
   }
   public default net.minecraft.tags.TagBuilder removeElement(net.minecraft.resources.ResourceLocation p0, java.lang.String p1) {
      return (net.minecraft.tags.TagBuilder)dev.neobridge.runtime.LateLink.stub(net.minecraft.tags.TagBuilder.class, this, ITagBuilderExtension.class, "net/neoforged/neoforge/common/extensions/ITagBuilderExtension", "removeElement");
   }
   public default net.minecraft.tags.TagBuilder removeElement(net.minecraft.resources.ResourceLocation p0) {
      return (net.minecraft.tags.TagBuilder)dev.neobridge.runtime.LateLink.stub(net.minecraft.tags.TagBuilder.class, this, ITagBuilderExtension.class, "net/neoforged/neoforge/common/extensions/ITagBuilderExtension", "removeElement");
   }
   public default net.minecraft.tags.TagBuilder removeTag(net.minecraft.resources.ResourceLocation p0, java.lang.String p1) {
      return (net.minecraft.tags.TagBuilder)dev.neobridge.runtime.LateLink.stub(net.minecraft.tags.TagBuilder.class, this, ITagBuilderExtension.class, "net/neoforged/neoforge/common/extensions/ITagBuilderExtension", "removeTag");
   }
   public default net.minecraft.tags.TagBuilder removeTag(net.minecraft.resources.ResourceLocation p0) {
      return (net.minecraft.tags.TagBuilder)dev.neobridge.runtime.LateLink.stub(net.minecraft.tags.TagBuilder.class, this, ITagBuilderExtension.class, "net/neoforged/neoforge/common/extensions/ITagBuilderExtension", "removeTag");
   }
}
