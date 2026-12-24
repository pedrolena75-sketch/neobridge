package net.neoforged.neoforge.client.gui.widget;

public class ExtendedSlider extends net.minecraft.client.gui.components.AbstractSliderButton {
   protected net.minecraft.network.chat.Component prefix;
   protected net.minecraft.network.chat.Component suffix;
   protected double minValue;
   protected double maxValue;
   protected double stepSize;
   protected boolean drawString;
   private java.text.DecimalFormat format;
   public ExtendedSlider(int p0, int p1, int p2, int p3, net.minecraft.network.chat.Component p4, net.minecraft.network.chat.Component p5, double p6, double p7, double p8, double p9, int p10, boolean p11) {
      super(0, 0, 0, 0, (net.minecraft.network.chat.Component)null, 0.0D);
      this.format = null;
   }
   public ExtendedSlider(int p0, int p1, int p2, int p3, net.minecraft.network.chat.Component p4, net.minecraft.network.chat.Component p5, double p6, double p7, double p8, boolean p9) {
      super(0, 0, 0, 0, (net.minecraft.network.chat.Component)null, 0.0D);
      this.format = null;
   }
   public double getValue() {
      return 0.0D;
   }
   public long getValueLong() {
      return 0L;
   }
   public int getValueInt() {
      return 0;
   }
   public void setValue(double p0) {
   }
   public java.lang.String getValueString() {
      return (java.lang.String)dev.neobridge.runtime.LateLink.stub(java.lang.String.class, this, ExtendedSlider.class, "net/neoforged/neoforge/client/gui/widget/ExtendedSlider", "getValueString");
   }
   public void onClick(double p0, double p1) {
   }
   protected void onDrag(double p0, double p1, double p2, double p3) {
   }
   public boolean keyPressed(int p0, int p1, int p2) {
      return false;
   }
   private void setValueFromMouse(double p0) {
   }
   private void setSliderValue(double p0) {
   }
   private double snapToNearest(double p0) {
      return 0.0D;
   }
   protected void updateMessage() {
   }
   protected void applyValue() {
   }
   public void renderWidget(net.minecraft.client.gui.GuiGraphics p0, int p1, int p2, float p3) {
   }
}
