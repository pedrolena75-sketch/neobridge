package net.neoforged.neoforge.client.event;

public class GatherSkippedAttributeTooltipsEvent extends net.neoforged.bus.api.Event {
   protected net.minecraft.world.item.ItemStack stack;
   protected net.neoforged.neoforge.common.util.AttributeTooltipContext ctx;
   private java.util.Set<net.minecraft.resources.ResourceLocation> skippedIds;
   private java.util.Set<net.minecraft.world.entity.EquipmentSlotGroup> skippedGroups;
   private boolean skipAll;
   public GatherSkippedAttributeTooltipsEvent(net.minecraft.world.item.ItemStack p0, net.neoforged.neoforge.common.util.AttributeTooltipContext p1) {
      this.stack = p0;
      this.ctx = p1;
   }
   public net.neoforged.neoforge.common.util.AttributeTooltipContext getContext() {
      return (net.neoforged.neoforge.common.util.AttributeTooltipContext)dev.neobridge.runtime.LateLink.stub(net.neoforged.neoforge.common.util.AttributeTooltipContext.class, this, GatherSkippedAttributeTooltipsEvent.class, "net/neoforged/neoforge/client/event/GatherSkippedAttributeTooltipsEvent", "getContext");
   }
   public net.minecraft.world.item.ItemStack getStack() {
      return this.stack;
   }
   public void skipId(net.minecraft.resources.ResourceLocation p0) {
   }
   public void skipGroup(net.minecraft.world.entity.EquipmentSlotGroup p0) {
   }
   public boolean isSkipped(net.minecraft.resources.ResourceLocation p0) {
      return false;
   }
   public boolean isSkipped(net.minecraft.world.entity.EquipmentSlotGroup p0) {
      return false;
   }
   public void setSkipAll(boolean p0) {
      this.skipAll = p0;
   }
   public boolean isSkippingAll() {
      return false;
   }
   protected java.util.Set<net.minecraft.resources.ResourceLocation> getSkippedIds() {
      return this.skippedIds;
   }
   protected java.util.Set<net.minecraft.world.entity.EquipmentSlotGroup> getSkippedGroups() {
      return this.skippedGroups;
   }
}
