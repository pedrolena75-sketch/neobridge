package net.neoforged.neoforge.client.gui.widget;

import java.text.DecimalFormat;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import org.lwjgl.glfw.GLFW;

/** Barra deslizante com minimo, maximo e passo. O campo vanilla "value" continua a ser a posicao, de 0 a 1. */
public class ExtendedSlider extends AbstractSliderButton {
   private static final int HANDLE_WIDTH = 8;
   protected Component prefix;
   protected Component suffix;
   protected double minValue;
   protected double maxValue;
   /** Zero ou menos: sem passos. */
   protected double stepSize;
   protected boolean drawString;
   private final DecimalFormat format;

   /** @param precision casas decimais, so usado quando nao ha passo */
   public ExtendedSlider(
      int x, int y, int width, int height, Component prefix, Component suffix, double minValue, double maxValue, double currentValue, double stepSize, int precision, boolean drawString
   ) {
      super(x, y, width, height, Component.empty(), 0.0);
      this.prefix = prefix;
      this.suffix = suffix;
      this.minValue = minValue;
      this.maxValue = maxValue;
      this.stepSize = Math.abs(stepSize);
      this.value = this.snapToNearest((currentValue - minValue) / (maxValue - minValue));
      this.drawString = drawString;
      this.format = new DecimalFormat(pattern(this.stepSize, precision));
      this.updateMessage();
   }

   public ExtendedSlider(int x, int y, int width, int height, Component prefix, Component suffix, double minValue, double maxValue, double currentValue, boolean drawString) {
      this(x, y, width, height, prefix, suffix, minValue, maxValue, currentValue, 1.0, 0, drawString);
   }

   private static String pattern(double step, int precision) {
      if (step == 0.0) {
         int digits = Math.min(precision, 4);
         return digits <= 0 ? "0" : "0." + "0".repeat(digits);
      }
      // as casas do proprio passo: 0.25 mostra "0.00"
      return Mth.equal(step, Math.floor(step)) ? "0" : Double.toString(step).replaceAll("\\d", "0");
   }

   public double getValue() {
      return this.value * (this.maxValue - this.minValue) + this.minValue;
   }

   public long getValueLong() {
      return Math.round(this.getValue());
   }

   public int getValueInt() {
      return (int)this.getValueLong();
   }

   public void setValue(double value) {
      this.setFraction((value - this.minValue) / (this.maxValue - this.minValue));
   }

   public String getValueString() {
      return this.format.format(this.getValue());
   }

   @Override
   public void onClick(double mouseX, double mouseY) {
      this.setValueFromMouse(mouseX);
   }

   @Override
   protected void onDrag(double mouseX, double mouseY, double dragX, double dragY) {
      this.setValueFromMouse(mouseX);
   }

   @Override
   public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
      if (keyCode != GLFW.GLFW_KEY_LEFT && keyCode != GLFW.GLFW_KEY_RIGHT) {
         return false;
      }
      // com o minimo a direita do maximo as setas trocam
      int direction = (keyCode == GLFW.GLFW_KEY_LEFT) == this.minValue > this.maxValue ? 1 : -1;
      if (this.stepSize <= 0.0) {
         this.setFraction(this.value + (double)direction / (this.width - HANDLE_WIDTH));
      } else {
         this.setValue(this.getValue() + direction * this.stepSize);
      }
      return false;
   }

   private void setValueFromMouse(double mouseX) {
      this.setFraction((mouseX - (this.getX() + HANDLE_WIDTH / 2)) / (this.width - HANDLE_WIDTH));
   }

   private void setFraction(double fraction) {
      double old = this.value;
      this.value = this.snapToNearest(fraction);
      if (!Mth.equal(old, this.value)) {
         this.applyValue();
      }
      this.updateMessage();
   }

   private double snapToNearest(double fraction) {
      fraction = Mth.clamp(fraction, 0.0, 1.0);
      if (this.stepSize <= 0.0) {
         return fraction;
      }
      double snapped = this.stepSize * Math.round(Mth.lerp(fraction, this.minValue, this.maxValue) / this.stepSize);
      snapped = Mth.clamp(snapped, Math.min(this.minValue, this.maxValue), Math.max(this.minValue, this.maxValue));
      return (snapped - this.minValue) / (this.maxValue - this.minValue);
   }

   @Override
   protected void updateMessage() {
      this.setMessage(this.drawString ? Component.empty().append(this.prefix).append(this.getValueString()).append(this.suffix) : Component.empty());
   }

   @Override
   protected void applyValue() {
   }

   @Override
   public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.renderWidget(graphics, mouseX, mouseY, partialTick);
   }
}
