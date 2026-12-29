package net.neoforged.neoforge.client.event;

public class GatherSkippedAttributeTooltipsEvent extends net.neoforged.bus.api.Event {
   protected net.minecraft.world.item.ItemStack stack;
   protected net.neoforged.neoforge.common.util.AttributeTooltipContext ctx;
   private java.util.Set<net.minecraft.resources.ResourceLocation> skippedIds = new java.util.HashSet<>();
   private java.util.Set<net.minecraft.world.entity.EquipmentSlotGroup> skippedGroups = new java.util.HashSet<>();
   private boolean skipAll;
   public GatherSkippedAttributeTooltipsEvent(net.minecraft.world.item.ItemStack p0, net.neoforged.neoforge.common.util.AttributeTooltipContext p1) {
      this.stack = p0;
      this.ctx = p1;
   }
   public net.neoforged.neoforge.common.util.AttributeTooltipContext getContext() {
      return this.ctx;
   }
   public net.minecraft.world.item.ItemStack getStack() {
      return this.stack;
   }
   public void skipId(net.minecraft.resources.ResourceLocation p0) {
      this.skippedIds.add(p0);
   }
   public void skipGroup(net.minecraft.world.entity.EquipmentSlotGroup p0) {
      this.skippedGroups.add(p0);
   }
   public boolean isSkipped(net.minecraft.resources.ResourceLocation p0) {
      return this.skipAll || this.skippedIds.contains(p0);
   }
   public boolean isSkipped(net.minecraft.world.entity.EquipmentSlotGroup p0) {
      return this.skipAll || this.skippedGroups.contains(p0);
   }
   public void setSkipAll(boolean p0) {
      this.skipAll = p0;
   }
   public boolean isSkippingAll() {
      return this.skipAll;
   }
   protected java.util.Set<net.minecraft.resources.ResourceLocation> getSkippedIds() {
      return this.skippedIds;
   }
   protected java.util.Set<net.minecraft.world.entity.EquipmentSlotGroup> getSkippedGroups() {
      return this.skippedGroups;
   }
}
