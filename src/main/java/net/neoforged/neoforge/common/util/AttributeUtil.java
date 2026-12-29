package net.neoforged.neoforge.common.util;

public class AttributeUtil {
   public static final net.minecraft.resources.ResourceLocation BASE_ATTACK_DAMAGE_ID = net.minecraft.world.item.Item.BASE_ATTACK_DAMAGE_ID;
   public static final net.minecraft.resources.ResourceLocation BASE_ATTACK_SPEED_ID = net.minecraft.world.item.Item.BASE_ATTACK_SPEED_ID;
   public static final net.minecraft.resources.ResourceLocation BASE_ENTITY_REACH_ID = net.minecraft.resources.ResourceLocation.withDefaultNamespace("base_entity_reach");
   public static final net.minecraft.resources.ResourceLocation FAKE_MERGED_ID = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("neoforge", "fake_merged_modifier");
   public static final java.util.Comparator<net.minecraft.world.entity.ai.attributes.AttributeModifier> ATTRIBUTE_MODIFIER_COMPARATOR = java.util.Comparator.comparing(net.minecraft.world.entity.ai.attributes.AttributeModifier::operation)
      .thenComparingDouble(modifier -> -Math.abs(modifier.amount()))
      .thenComparing(net.minecraft.world.entity.ai.attributes.AttributeModifier::id);
   private static final org.apache.logging.log4j.Logger LOGGER = null;
   public AttributeUtil() {
   }
   public static void addAttributeTooltips(net.minecraft.world.item.ItemStack p0, java.util.function.Consumer<net.minecraft.network.chat.Component> p1, net.neoforged.neoforge.common.util.AttributeTooltipContext p2) {
      dev.neobridge.compat.AttributeTooltips.write(p0, p1, p2, () -> applyModifierTooltips(p0, p1, p2));
   }
   public static void applyModifierTooltips(net.minecraft.world.item.ItemStack p0, java.util.function.Consumer<net.minecraft.network.chat.Component> p1, net.neoforged.neoforge.common.util.AttributeTooltipContext p2) {
      ((dev.neobridge.compat.AttributeTooltips.Lines)(Object)p0).neobridge$attributeLines(p1, p2.player());
   }
   public static void applyTextFor(net.minecraft.world.item.ItemStack p0, java.util.function.Consumer<net.minecraft.network.chat.Component> p1, com.google.common.collect.Multimap<net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute>, net.minecraft.world.entity.ai.attributes.AttributeModifier> p2, net.neoforged.neoforge.common.util.AttributeTooltipContext p3) {
   }
   public static void addPotionTooltip(java.util.List<com.mojang.datafixers.util.Pair<net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute>, net.minecraft.world.entity.ai.attributes.AttributeModifier>> p0, java.util.function.Consumer<net.minecraft.network.chat.Component> p1) {
   }
   public static com.google.common.collect.Multimap<net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute>, net.minecraft.world.entity.ai.attributes.AttributeModifier> sortedMap() {
      return com.google.common.collect.TreeMultimap.create(java.util.Comparator.comparing(attribute -> attribute.getRegisteredName()), ATTRIBUTE_MODIFIER_COMPARATOR);
   }
   public static com.google.common.collect.Multimap<net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute>, net.minecraft.world.entity.ai.attributes.AttributeModifier> getSortedModifiers(net.minecraft.world.item.ItemStack p0, net.minecraft.world.entity.EquipmentSlotGroup p1) {
      com.google.common.collect.Multimap<net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute>, net.minecraft.world.entity.ai.attributes.AttributeModifier> sorted = sortedMap();
      p0.forEachModifier(p1, sorted::put);
      return sorted;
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
         return "BaseModifier[base=" + this.base + ", children=" + this.children + "]";
      }
      public final int hashCode() {
         return java.util.Objects.hash(this.base, this.children);
      }
      public final boolean equals(java.lang.Object p0) {
         return p0 instanceof BaseModifier other && java.util.Objects.equals(this.base, other.base) && java.util.Objects.equals(this.children, other.children);
      }
      public net.minecraft.world.entity.ai.attributes.AttributeModifier base() {
         return this.base;
      }
      public java.util.List<net.minecraft.world.entity.ai.attributes.AttributeModifier> children() {
         return this.children;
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
