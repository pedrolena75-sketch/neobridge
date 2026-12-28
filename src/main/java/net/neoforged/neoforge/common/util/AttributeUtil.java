package net.neoforged.neoforge.common.util;

public class AttributeUtil {
   public static final net.minecraft.resources.ResourceLocation BASE_ATTACK_DAMAGE_ID = null;
   public static final net.minecraft.resources.ResourceLocation BASE_ATTACK_SPEED_ID = null;
   public static final net.minecraft.resources.ResourceLocation BASE_ENTITY_REACH_ID = null;
   public static final net.minecraft.resources.ResourceLocation FAKE_MERGED_ID = null;
   public static final java.util.Comparator<net.minecraft.world.entity.ai.attributes.AttributeModifier> ATTRIBUTE_MODIFIER_COMPARATOR = null;
   private static final org.apache.logging.log4j.Logger LOGGER = null;
   public AttributeUtil() {
   }
   public static void addAttributeTooltips(net.minecraft.world.item.ItemStack p0, java.util.function.Consumer<net.minecraft.network.chat.Component> p1, net.neoforged.neoforge.common.util.AttributeTooltipContext p2) {
   }
   public static void applyModifierTooltips(net.minecraft.world.item.ItemStack p0, java.util.function.Consumer<net.minecraft.network.chat.Component> p1, net.neoforged.neoforge.common.util.AttributeTooltipContext p2) {
   }
   public static void applyTextFor(net.minecraft.world.item.ItemStack p0, java.util.function.Consumer<net.minecraft.network.chat.Component> p1, com.google.common.collect.Multimap<net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute>, net.minecraft.world.entity.ai.attributes.AttributeModifier> p2, net.neoforged.neoforge.common.util.AttributeTooltipContext p3) {
   }
   public static void addPotionTooltip(java.util.List<com.mojang.datafixers.util.Pair<net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute>, net.minecraft.world.entity.ai.attributes.AttributeModifier>> p0, java.util.function.Consumer<net.minecraft.network.chat.Component> p1) {
   }
   public static com.google.common.collect.Multimap<net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute>, net.minecraft.world.entity.ai.attributes.AttributeModifier> sortedMap() {
      return (com.google.common.collect.Multimap<net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute>, net.minecraft.world.entity.ai.attributes.AttributeModifier>)dev.neobridge.runtime.LateLink.stub(com.google.common.collect.Multimap.class, null, AttributeUtil.class, "net/neoforged/neoforge/common/util/AttributeUtil", "sortedMap");
   }
   public static com.google.common.collect.Multimap<net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute>, net.minecraft.world.entity.ai.attributes.AttributeModifier> getSortedModifiers(net.minecraft.world.item.ItemStack p0, net.minecraft.world.entity.EquipmentSlotGroup p1) {
      return (com.google.common.collect.Multimap<net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute>, net.minecraft.world.entity.ai.attributes.AttributeModifier>)dev.neobridge.runtime.LateLink.stub(com.google.common.collect.Multimap.class, null, AttributeUtil.class, "net/neoforged/neoforge/common/util/AttributeUtil", "getSortedModifiers");
   }
   private static net.minecraft.network.chat.MutableComponent listHeader() {
      return (net.minecraft.network.chat.MutableComponent)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.chat.MutableComponent.class, null, AttributeUtil.class, "net/neoforged/neoforge/common/util/AttributeUtil", "listHeader");
   }
   private static net.minecraft.world.item.TooltipFlag getTooltipFlag() {
      return (net.minecraft.world.item.TooltipFlag)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.item.TooltipFlag.class, null, AttributeUtil.class, "net/neoforged/neoforge/common/util/AttributeUtil", "getTooltipFlag");
   }

   final static class BaseModifier {
      private net.minecraft.world.entity.ai.attributes.AttributeModifier base;
      private java.util.List<net.minecraft.world.entity.ai.attributes.AttributeModifier> children;
      private BaseModifier(net.minecraft.world.entity.ai.attributes.AttributeModifier p0, java.util.List<net.minecraft.world.entity.ai.attributes.AttributeModifier> p1) {
         this.base = p0;
         this.children = p1;
      }
      public final java.lang.String toString() {
         return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, AttributeUtil.BaseModifier.class, "net/neoforged/neoforge/common/util/AttributeUtil$BaseModifier", "toString");
      }
      public final int hashCode() {
         return java.util.Objects.hash(this.base, this.children);
      }
      public final boolean equals(java.lang.Object p0) {
         return p0 instanceof BaseModifier other && java.util.Objects.equals(this.base, other.base) && java.util.Objects.equals(this.children, other.children);
      }
      public net.minecraft.world.entity.ai.attributes.AttributeModifier base() {
         return (net.minecraft.world.entity.ai.attributes.AttributeModifier)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.entity.ai.attributes.AttributeModifier.class, this, AttributeUtil.BaseModifier.class, "net/neoforged/neoforge/common/util/AttributeUtil$BaseModifier", "base");
      }
      public java.util.List<net.minecraft.world.entity.ai.attributes.AttributeModifier> children() {
         return (java.util.List<net.minecraft.world.entity.ai.attributes.AttributeModifier>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, this, AttributeUtil.BaseModifier.class, "net/neoforged/neoforge/common/util/AttributeUtil$BaseModifier", "children");
      }
   }

   static class ClientAccess {
      private ClientAccess() {
      }
      static net.minecraft.world.item.TooltipFlag getTooltipFlag() {
         return (net.minecraft.world.item.TooltipFlag)dev.neobridge.runtime.LateLink.stub(net.minecraft.world.item.TooltipFlag.class, null, AttributeUtil.ClientAccess.class, "net/neoforged/neoforge/common/util/AttributeUtil$ClientAccess", "getTooltipFlag");
      }
   }

   static class MergedModifierData {
      double sum;
      boolean isMerged;
      private java.util.List<net.minecraft.world.entity.ai.attributes.AttributeModifier> children;
      private MergedModifierData() {
      }
   }
}
