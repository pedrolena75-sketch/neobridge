package net.neoforged.neoforge.client.gui;

public class ModMismatchDisconnectedScreen extends net.minecraft.client.gui.screens.Screen {
   private static final org.slf4j.Logger LOGGER = null;
   private net.minecraft.network.chat.Component reason;
   private net.minecraft.client.gui.components.MultiLineLabel message;
   private net.neoforged.neoforge.client.gui.ModMismatchDisconnectedScreen.MismatchInfoPanel scrollList;
   private net.minecraft.client.gui.screens.Screen parent;
   private int textHeight;
   private java.nio.file.Path modsDir;
   private java.nio.file.Path logFile;
   private int listHeight;
   private java.util.Map<net.minecraft.resources.ResourceLocation, net.minecraft.network.chat.Component> mismatchedChannelData;
   public ModMismatchDisconnectedScreen(net.minecraft.client.gui.screens.Screen p0, net.minecraft.network.chat.Component p1, java.util.Map<net.minecraft.resources.ResourceLocation, net.minecraft.network.chat.Component> p2) {
      super((net.minecraft.network.chat.Component)null);
      this.reason = p1;
      this.parent = p0;
      this.modsDir = null;
      this.logFile = null;
      this.listHeight = 0;
      this.mismatchedChannelData = p2;
   }
   protected void init() {
   }
   public void render(net.minecraft.client.gui.GuiGraphics p0, int p1, int p2, float p3) {
   }

   static class MismatchInfoPanel extends net.neoforged.neoforge.client.gui.widget.ScrollPanel {
      private int nameIndent;
      private int tableWidth;
      private int nameWidth;
      private int versionWidth;
      private java.util.List<org.apache.commons.lang3.tuple.Pair<net.minecraft.util.FormattedCharSequence, net.minecraft.util.FormattedCharSequence>> lineTable;
      private int contentSize;
      private boolean oneChannelPerEntry;
      public MismatchInfoPanel(net.neoforged.neoforge.client.gui.ModMismatchDisconnectedScreen p0, net.minecraft.client.Minecraft p1, int p2, int p3, int p4, int p5) {
         super((net.minecraft.client.Minecraft)null, 0, 0, 0, 0);
         this.nameIndent = p2;
         this.tableWidth = p3;
         this.nameWidth = p4;
         this.versionWidth = p5;
      }
      private void updateListContent() {
      }
      private java.util.Map<java.util.List<net.minecraft.resources.ResourceLocation>, net.minecraft.network.chat.Component> sortAndMergeChannelData(java.util.Map<net.minecraft.resources.ResourceLocation, net.minecraft.network.chat.Component> p0) {
         return (java.util.Map<java.util.List<net.minecraft.resources.ResourceLocation>, net.minecraft.network.chat.Component>)dev.neobridge.runtime.LateLink.stub(java.util.Map.class, this, ModMismatchDisconnectedScreen.MismatchInfoPanel.class, "net/neoforged/neoforge/client/gui/ModMismatchDisconnectedScreen$MismatchInfoPanel", "sortAndMergeChannelData");
      }
      private java.util.List<org.apache.commons.lang3.tuple.Pair<net.minecraft.util.FormattedCharSequence, net.minecraft.util.FormattedCharSequence>> splitLineToWidth(net.minecraft.network.chat.MutableComponent p0, net.minecraft.network.chat.MutableComponent p1) {
         return (java.util.List<org.apache.commons.lang3.tuple.Pair<net.minecraft.util.FormattedCharSequence, net.minecraft.util.FormattedCharSequence>>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, this, ModMismatchDisconnectedScreen.MismatchInfoPanel.class, "net/neoforged/neoforge/client/gui/ModMismatchDisconnectedScreen$MismatchInfoPanel", "splitLineToWidth");
      }
      private net.minecraft.network.chat.MutableComponent toChannelComponent(java.util.List<net.minecraft.resources.ResourceLocation> p0, net.minecraft.ChatFormatting p1) {
         return (net.minecraft.network.chat.MutableComponent)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.chat.MutableComponent.class, this, ModMismatchDisconnectedScreen.MismatchInfoPanel.class, "net/neoforged/neoforge/client/gui/ModMismatchDisconnectedScreen$MismatchInfoPanel", "toChannelComponent");
      }
      public void toggleSimplifiedView() {
      }
      protected int getContentHeight() {
         return 0;
      }
      protected void drawPanel(net.minecraft.client.gui.GuiGraphics p0, int p1, int p2, com.mojang.blaze3d.vertex.Tesselator p3, int p4, int p5) {
      }
      public void render(net.minecraft.client.gui.GuiGraphics p0, int p1, int p2, float p3) {
      }
      public net.minecraft.network.chat.Style getComponentStyleAt(double p0, double p1) {
         return (net.minecraft.network.chat.Style)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.chat.Style.class, this, ModMismatchDisconnectedScreen.MismatchInfoPanel.class, "net/neoforged/neoforge/client/gui/ModMismatchDisconnectedScreen$MismatchInfoPanel", "getComponentStyleAt");
      }
      public boolean mouseClicked(double p0, double p1, int p2) {
         return false;
      }
      public net.minecraft.client.gui.narration.NarratableEntry.NarrationPriority narrationPriority() {
         return (net.minecraft.client.gui.narration.NarratableEntry.NarrationPriority)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.gui.narration.NarratableEntry.NarrationPriority.class, this, ModMismatchDisconnectedScreen.MismatchInfoPanel.class, "net/neoforged/neoforge/client/gui/ModMismatchDisconnectedScreen$MismatchInfoPanel", "narrationPriority");
      }
      public void updateNarration(net.minecraft.client.gui.narration.NarrationElementOutput p0) {
      }
   }
}
