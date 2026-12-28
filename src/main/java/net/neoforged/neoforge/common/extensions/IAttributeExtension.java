package net.neoforged.neoforge.common.extensions;

public interface IAttributeExtension {
   public static final java.text.DecimalFormat FORMAT = new java.text.DecimalFormat("#.##", java.text.DecimalFormatSymbols.getInstance(java.util.Locale.ROOT));
   public default net.minecraft.network.chat.MutableComponent toValueComponent(net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation p0, double p1, net.minecraft.world.item.TooltipFlag p2) {
      return (net.minecraft.network.chat.MutableComponent)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.chat.MutableComponent.class, this, IAttributeExtension.class, "net/neoforged/neoforge/common/extensions/IAttributeExtension", "toValueComponent");
   }
   public default net.minecraft.network.chat.MutableComponent toComponent(net.minecraft.world.entity.ai.attributes.AttributeModifier p0, net.minecraft.world.item.TooltipFlag p1) {
      return (net.minecraft.network.chat.MutableComponent)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.chat.MutableComponent.class, this, IAttributeExtension.class, "net/neoforged/neoforge/common/extensions/IAttributeExtension", "toComponent");
   }
   public default net.minecraft.network.chat.Component getDebugInfo(net.minecraft.world.entity.ai.attributes.AttributeModifier p0, net.minecraft.world.item.TooltipFlag p1) {
      return (net.minecraft.network.chat.Component)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.chat.Component.class, this, IAttributeExtension.class, "net/neoforged/neoforge/common/extensions/IAttributeExtension", "getDebugInfo");
   }
   public default net.minecraft.resources.ResourceLocation getBaseId() {
      return (net.minecraft.resources.ResourceLocation)dev.neobridge.runtime.LateLink.stub(net.minecraft.resources.ResourceLocation.class, this, IAttributeExtension.class, "net/neoforged/neoforge/common/extensions/IAttributeExtension", "getBaseId");
   }
   public default net.minecraft.network.chat.MutableComponent toBaseComponent(double p0, double p1, boolean p2, net.minecraft.world.item.TooltipFlag p3) {
      return (net.minecraft.network.chat.MutableComponent)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.chat.MutableComponent.class, this, IAttributeExtension.class, "net/neoforged/neoforge/common/extensions/IAttributeExtension", "toBaseComponent");
   }
   public abstract net.minecraft.network.chat.TextColor getMergedStyle(boolean p0);
   public static boolean isNullOrAddition(net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation p0) {
      return false;
   }
}
