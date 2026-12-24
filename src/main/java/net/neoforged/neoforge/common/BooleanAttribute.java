package net.neoforged.neoforge.common;

public class BooleanAttribute extends net.minecraft.world.entity.ai.attributes.Attribute {
   public BooleanAttribute(java.lang.String p0, boolean p1) {
      super((java.lang.String)null, 0.0D);
   }
   public double sanitizeValue(double p0) {
      return 0.0D;
   }
   public net.minecraft.network.chat.MutableComponent toValueComponent(net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation p0, double p1, net.minecraft.world.item.TooltipFlag p2) {
      return null;
   }
   public net.minecraft.network.chat.MutableComponent toComponent(net.minecraft.world.entity.ai.attributes.AttributeModifier p0, net.minecraft.world.item.TooltipFlag p1) {
      return null;
   }
}
