/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.client.gui;

public class ModListScreen extends net.minecraft.client.gui.screens.Screen {
   private static final org.apache.logging.log4j.Logger LOGGER = null;
   private static final int PADDING = 0;
   private net.minecraft.client.gui.screens.Screen parentScreen;
   private net.neoforged.neoforge.client.gui.widget.ModListWidget modList;
   private net.neoforged.neoforge.client.gui.ModListScreen.InfoPanel modInfo;
   private net.neoforged.neoforge.client.gui.widget.ModListWidget.ModEntry selected;
   private int listWidth;
   private java.util.List<net.neoforged.fml.ModContainer> mods;
   private java.util.List<net.neoforged.fml.ModContainer> unsortedMods;
   private net.minecraft.client.gui.components.Button configButton;
   private net.minecraft.client.gui.components.Button openModsFolderButton;
   private net.minecraft.client.gui.components.Button doneButton;
   private int buttonMargin;
   private int numButtons;
   private java.lang.String lastFilterText;
   private net.minecraft.client.gui.components.EditBox search;
   private boolean sorted;
   private net.neoforged.neoforge.client.gui.ModListScreen.SortType sortType;
   public ModListScreen(net.minecraft.client.gui.screens.Screen p0) {
      super((net.minecraft.network.chat.Component)null);
      this.unsortedMods = null;
   }
   private static java.lang.String stripControlCodes(java.lang.String p0) {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, null, ModListScreen.class, "net/neoforged/neoforge/client/gui/ModListScreen", "stripControlCodes");
   }
   public void init() {
   }
   private void displayModConfig() {
   }
   public void tick() {
   }
   public <T extends net.minecraft.client.gui.components.ObjectSelectionList.Entry<T>> void buildModList(java.util.function.Consumer<T> p0, java.util.function.Function<net.neoforged.fml.ModContainer, T> p1) {
   }
   private void reloadMods() {
   }
   private void resortMods(net.neoforged.neoforge.client.gui.ModListScreen.SortType p0) {
   }
   public void render(net.minecraft.client.gui.GuiGraphics p0, int p1, int p2, float p3) {
   }
   public net.minecraft.client.Minecraft getMinecraftInstance() {
      return (net.minecraft.client.Minecraft)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.Minecraft.class, this, ModListScreen.class, "net/neoforged/neoforge/client/gui/ModListScreen", "getMinecraftInstance");
   }
   public net.minecraft.client.gui.Font getFontRenderer() {
      return (net.minecraft.client.gui.Font)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.gui.Font.class, this, ModListScreen.class, "net/neoforged/neoforge/client/gui/ModListScreen", "getFontRenderer");
   }
   public void setSelected(net.neoforged.neoforge.client.gui.widget.ModListWidget.ModEntry p0) {
      this.selected = p0;
   }
   private void updateCache() {
   }
   public void resize(net.minecraft.client.Minecraft p0, int p1, int p2) {
   }
   public void onClose() {
   }

   static class InfoPanel extends net.neoforged.neoforge.client.gui.widget.ScrollPanel {
      private net.minecraft.resources.ResourceLocation logoPath;
      private net.neoforged.neoforge.common.util.Size2i logoDims;
      private java.util.List<net.minecraft.util.FormattedCharSequence> lines;
      InfoPanel(net.neoforged.neoforge.client.gui.ModListScreen p0, net.minecraft.client.Minecraft p1, int p2, int p3, int p4) {
         super((net.minecraft.client.Minecraft)null, 0, 0, 0, 0);
      }
      void setInfo(java.util.List<java.lang.String> p0, net.minecraft.resources.ResourceLocation p1, net.neoforged.neoforge.common.util.Size2i p2) {
      }
      void clearInfo() {
      }
      private java.util.List<net.minecraft.util.FormattedCharSequence> resizeContent(java.util.List<java.lang.String> p0) {
         return (java.util.List<net.minecraft.util.FormattedCharSequence>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, this, ModListScreen.InfoPanel.class, "net/neoforged/neoforge/client/gui/ModListScreen$InfoPanel", "resizeContent");
      }
      public int getContentHeight() {
         return 0;
      }
      protected int getScrollAmount() {
         return 0;
      }
      protected void drawPanel(net.minecraft.client.gui.GuiGraphics p0, int p1, int p2, com.mojang.blaze3d.vertex.Tesselator p3, int p4, int p5) {
      }
      private net.minecraft.network.chat.Style findTextLine(int p0, int p1) {
         return (net.minecraft.network.chat.Style)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.chat.Style.class, this, ModListScreen.InfoPanel.class, "net/neoforged/neoforge/client/gui/ModListScreen$InfoPanel", "findTextLine");
      }
      public boolean mouseClicked(double p0, double p1, int p2) {
         return false;
      }
      public net.minecraft.client.gui.narration.NarratableEntry.NarrationPriority narrationPriority() {
         return (net.minecraft.client.gui.narration.NarratableEntry.NarrationPriority)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.gui.narration.NarratableEntry.NarrationPriority.class, this, ModListScreen.InfoPanel.class, "net/neoforged/neoforge/client/gui/ModListScreen$InfoPanel", "narrationPriority");
      }
      public void updateNarration(net.minecraft.client.gui.narration.NarrationElementOutput p0) {
      }
   }

   enum SortType implements java.util.Comparator<net.neoforged.fml.ModContainer> {
      NORMAL, A_TO_Z, Z_TO_A;
      net.minecraft.client.gui.components.Button button;
      private SortType() {
      }
      protected int compare(java.lang.String p0, java.lang.String p1) {
         return 0;
      }
      public int compare(net.neoforged.fml.ModContainer p0, net.neoforged.fml.ModContainer p1) {
         return 0;
      }
      net.minecraft.network.chat.Component getButtonText() {
         return (net.minecraft.network.chat.Component)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.chat.Component.class, this, ModListScreen.SortType.class, "net/neoforged/neoforge/client/gui/ModListScreen$SortType", "getButtonText");
      }
   }
}
