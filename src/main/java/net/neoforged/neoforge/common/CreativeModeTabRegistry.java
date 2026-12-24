package net.neoforged.neoforge.common;

public final class CreativeModeTabRegistry {
   private static final org.slf4j.Logger LOGGER = null;
   private static final net.minecraft.resources.ResourceLocation CREATIVE_MODE_TAB_ORDERING_JSON = null;
   private static final java.util.List<net.minecraft.world.item.CreativeModeTab> SORTED_TABS = null;
   private static final java.util.List<net.minecraft.world.item.CreativeModeTab> SORTED_TABS_VIEW = null;
   private static final java.util.List<net.minecraft.world.item.CreativeModeTab> DEFAULT_TABS = null;
   private static final com.google.common.collect.Multimap<net.minecraft.resources.ResourceLocation, net.minecraft.resources.ResourceLocation> edges = null;
   public CreativeModeTabRegistry() {
   }
   public static java.util.List<net.minecraft.world.item.CreativeModeTab> getSortedCreativeModeTabs() {
      return null;
   }
   public static java.util.List<net.minecraft.world.item.CreativeModeTab> getDefaultTabs() {
      return null;
   }
   public static net.minecraft.world.item.CreativeModeTab getTab(net.minecraft.resources.ResourceLocation p0) {
      return null;
   }
   public static net.minecraft.resources.ResourceLocation getName(net.minecraft.world.item.CreativeModeTab p0) {
      return null;
   }
   static net.minecraft.server.packs.resources.PreparableReloadListener getReloadListener() {
      return null;
   }
   private static void recalculateItemCreativeModeTabs() {
   }
   private static void setCreativeModeTabOrder(java.util.List<net.minecraft.world.item.CreativeModeTab> p0) {
   }
   private static void runInServerThreadIfPossible(it.unimi.dsi.fastutil.booleans.BooleanConsumer p0) {
   }
   public static void sortTabs() {
   }
   private static void addTabOrder(net.minecraft.world.item.CreativeModeTab p0, net.minecraft.resources.ResourceLocation p1) {
   }
}
