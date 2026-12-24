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
      return null;
   }
   public static com.google.common.collect.Multimap<net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute>, net.minecraft.world.entity.ai.attributes.AttributeModifier> getSortedModifiers(net.minecraft.world.item.ItemStack p0, net.minecraft.world.entity.EquipmentSlotGroup p1) {
      return null;
   }
   private static net.minecraft.network.chat.MutableComponent listHeader() {
      return null;
   }
   private static net.minecraft.world.item.TooltipFlag getTooltipFlag() {
      return null;
   }

   final static class BaseModifier {
      private net.minecraft.world.entity.ai.attributes.AttributeModifier base;
      private java.util.List<net.minecraft.world.entity.ai.attributes.AttributeModifier> children;
      private BaseModifier(net.minecraft.world.entity.ai.attributes.AttributeModifier p0, java.util.List<net.minecraft.world.entity.ai.attributes.AttributeModifier> p1) {
         this.base = p0;
         this.children = p1;
      }
      public final java.lang.String toString() {
         return null;
      }
      public final int hashCode() {
         return 0;
      }
      public final boolean equals(java.lang.Object p0) {
         return false;
      }
      public net.minecraft.world.entity.ai.attributes.AttributeModifier base() {
         return null;
      }
      public java.util.List<net.minecraft.world.entity.ai.attributes.AttributeModifier> children() {
         return null;
      }
   }

   static class ClientAccess {
      private ClientAccess() {
      }
      static net.minecraft.world.item.TooltipFlag getTooltipFlag() {
         return null;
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
