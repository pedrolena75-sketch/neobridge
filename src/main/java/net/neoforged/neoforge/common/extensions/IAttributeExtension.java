package net.neoforged.neoforge.common.extensions;

public interface IAttributeExtension {
   public static final java.text.DecimalFormat FORMAT = null;
   public default net.minecraft.network.chat.MutableComponent toValueComponent(net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation p0, double p1, net.minecraft.world.item.TooltipFlag p2) {
      return null;
   }
   public default net.minecraft.network.chat.MutableComponent toComponent(net.minecraft.world.entity.ai.attributes.AttributeModifier p0, net.minecraft.world.item.TooltipFlag p1) {
      return null;
   }
   public default net.minecraft.network.chat.Component getDebugInfo(net.minecraft.world.entity.ai.attributes.AttributeModifier p0, net.minecraft.world.item.TooltipFlag p1) {
      return null;
   }
   public default net.minecraft.resources.ResourceLocation getBaseId() {
      return null;
   }
   public default net.minecraft.network.chat.MutableComponent toBaseComponent(double p0, double p1, boolean p2, net.minecraft.world.item.TooltipFlag p3) {
      return null;
   }
   public abstract net.minecraft.network.chat.TextColor getMergedStyle(boolean p0);
   public static boolean isNullOrAddition(net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation p0) {
      return false;
   }
}
