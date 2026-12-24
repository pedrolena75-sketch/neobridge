package net.neoforged.neoforge.client.gui.widget;

public abstract class ScrollPanel extends net.minecraft.client.gui.components.events.AbstractContainerEventHandler implements net.minecraft.client.gui.components.Renderable,net.minecraft.client.gui.narration.NarratableEntry {
   private net.minecraft.client.Minecraft client;
   protected int width;
   protected int height;
   protected int top;
   protected int bottom;
   protected int right;
   protected int left;
   private boolean scrolling;
   protected float scrollDistance;
   protected boolean captureMouse;
   protected int border;
   private int barWidth;
   private int barLeft;
   private int barBgColor;
   private int barColor;
   private int barBorderColor;
   public ScrollPanel(net.minecraft.client.Minecraft p0, int p1, int p2, int p3, int p4) {
      this.client = p0;
      this.width = p1;
      this.height = p2;
      this.top = p3;
      this.bottom = p4;
      this.right = 0;
      this.left = 0;
      this.border = 0;
      this.barWidth = 0;
      this.barLeft = 0;
      this.barBgColor = 0;
      this.barColor = 0;
      this.barBorderColor = 0;
   }
   public ScrollPanel(net.minecraft.client.Minecraft p0, int p1, int p2, int p3, int p4, int p5) {
      this.client = p0;
      this.width = p1;
      this.height = p2;
      this.top = p3;
      this.bottom = p4;
      this.right = p5;
      this.left = 0;
      this.border = 0;
      this.barWidth = 0;
      this.barLeft = 0;
      this.barBgColor = 0;
      this.barColor = 0;
      this.barBorderColor = 0;
   }
   public ScrollPanel(net.minecraft.client.Minecraft p0, int p1, int p2, int p3, int p4, int p5, int p6) {
      this.client = p0;
      this.width = p1;
      this.height = p2;
      this.top = p3;
      this.bottom = p4;
      this.right = p5;
      this.left = p6;
      this.border = 0;
      this.barWidth = 0;
      this.barLeft = 0;
      this.barBgColor = 0;
      this.barColor = 0;
      this.barBorderColor = 0;
   }
   public ScrollPanel(net.minecraft.client.Minecraft p0, int p1, int p2, int p3, int p4, int p5, int p6, int p7, int p8, int p9) {
      this.client = p0;
      this.width = p1;
      this.height = p2;
      this.top = p3;
      this.bottom = p4;
      this.right = p5;
      this.left = p6;
      this.border = p7;
      this.barWidth = p8;
      this.barLeft = p9;
      this.barBgColor = 0;
      this.barColor = 0;
      this.barBorderColor = 0;
   }
   protected abstract int getContentHeight();
   protected void drawBackground(net.minecraft.client.gui.GuiGraphics p0, com.mojang.blaze3d.vertex.Tesselator p1, float p2) {
   }
   protected abstract void drawPanel(net.minecraft.client.gui.GuiGraphics p0, int p1, int p2, com.mojang.blaze3d.vertex.Tesselator p3, int p4, int p5);
   protected boolean clickPanel(double p0, double p1, int p2) {
      return false;
   }
   private int getMaxScroll() {
      return 0;
   }
   private void applyScrollLimits() {
   }
   public boolean mouseScrolled(double p0, double p1, double p2, double p3) {
      return false;
   }
   protected int getScrollAmount() {
      return 0;
   }
   public boolean isMouseOver(double p0, double p1) {
      return false;
   }
   public boolean mouseClicked(double p0, double p1, int p2) {
      return false;
   }
   public boolean mouseReleased(double p0, double p1, int p2) {
      return false;
   }
   private int getBarHeight() {
      return 0;
   }
   public boolean mouseDragged(double p0, double p1, int p2, double p3, double p4) {
      return false;
   }
   public void render(net.minecraft.client.gui.GuiGraphics p0, int p1, int p2, float p3) {
   }
   protected void drawGradientRect(net.minecraft.client.gui.GuiGraphics p0, int p1, int p2, int p3, int p4, int p5, int p6) {
   }
   public java.util.List<? extends net.minecraft.client.gui.components.events.GuiEventListener> children() {
      return (java.util.List<? extends net.minecraft.client.gui.components.events.GuiEventListener>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, this, ScrollPanel.class, "net/neoforged/neoforge/client/gui/widget/ScrollPanel", "children");
   }
}
