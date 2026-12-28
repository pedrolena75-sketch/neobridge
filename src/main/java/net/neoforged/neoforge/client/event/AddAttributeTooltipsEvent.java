package net.neoforged.neoforge.client.event;

public class AddAttributeTooltipsEvent extends net.neoforged.bus.api.Event {
   protected net.minecraft.world.item.ItemStack stack;
   protected java.util.function.Consumer<net.minecraft.network.chat.Component> tooltip;
   protected net.neoforged.neoforge.common.util.AttributeTooltipContext ctx;
   public AddAttributeTooltipsEvent(net.minecraft.world.item.ItemStack p0, java.util.function.Consumer<net.minecraft.network.chat.Component> p1, net.neoforged.neoforge.common.util.AttributeTooltipContext p2) {
      this.stack = p0;
      this.tooltip = p1;
      this.ctx = p2;
   }
   public net.neoforged.neoforge.common.util.AttributeTooltipContext getContext() {
      return this.ctx;
   }
   public net.minecraft.world.item.ItemStack getStack() {
      return this.stack;
   }
   public void addTooltipLines(net.minecraft.network.chat.Component... p0) {
      for (net.minecraft.network.chat.Component line : p0) {
         this.tooltip.accept(line);
      }
   }
   public boolean shouldShow() {
      return this.stack.getOrDefault(net.minecraft.core.component.DataComponents.ATTRIBUTE_MODIFIERS, net.minecraft.world.item.component.ItemAttributeModifiers.EMPTY).showInTooltip();
   }
}
