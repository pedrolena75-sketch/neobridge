package net.neoforged.neoforge.common;

public class PercentageAttribute extends net.minecraft.world.entity.ai.attributes.RangedAttribute {
   protected double scaleFactor;
   public PercentageAttribute(java.lang.String p0, double p1, double p2, double p3, double p4) {
      super((java.lang.String)null, 0.0D, 0.0D, 0.0D);
      this.scaleFactor = p1;
   }
   public PercentageAttribute(java.lang.String p0, double p1, double p2, double p3) {
      super((java.lang.String)null, 0.0D, 0.0D, 0.0D);
      this.scaleFactor = p1;
   }
   public net.minecraft.network.chat.MutableComponent toValueComponent(net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation p0, double p1, net.minecraft.world.item.TooltipFlag p2) {
      return (net.minecraft.network.chat.MutableComponent)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.chat.MutableComponent.class, this, PercentageAttribute.class, "net/neoforged/neoforge/common/PercentageAttribute", "toValueComponent");
   }
}
