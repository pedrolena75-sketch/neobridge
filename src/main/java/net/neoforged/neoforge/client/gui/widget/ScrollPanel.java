package net.neoforged.neoforge.client.gui.widget;

import com.mojang.blaze3d.vertex.Tesselator;
import java.util.Collections;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.AbstractContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.util.Mth;

/** Painel com barra de deslocamento; o mod so diz a altura do conteudo e desenha-o. */
public abstract class ScrollPanel extends AbstractContainerEventHandler implements Renderable, NarratableEntry {
   private static final int BAR_BACKGROUND = 0xFF000000;
   private static final int BAR_COLOR = 0xFF808080;
   private static final int BAR_BORDER = 0xFFC0C0C0;
   private final Minecraft client;
   protected final int width;
   protected final int height;
   protected final int top;
   protected final int bottom;
   protected final int right;
   protected final int left;
   private boolean scrolling;
   protected float scrollDistance;
   protected boolean captureMouse = true;
   protected final int border;
   private final int barWidth;
   private final int barLeft;
   private final int barBgColor;
   private final int barColor;
   private final int barBorderColor;

   public ScrollPanel(Minecraft client, int width, int height, int top, int left) {
      this(client, width, height, top, left, 4);
   }

   public ScrollPanel(Minecraft client, int width, int height, int top, int left, int border) {
      this(client, width, height, top, left, border, 6);
   }

   public ScrollPanel(Minecraft client, int width, int height, int top, int left, int border, int barWidth) {
      this(client, width, height, top, left, border, barWidth, BAR_BACKGROUND, BAR_COLOR, BAR_BORDER);
   }

   public ScrollPanel(
      Minecraft client, int width, int height, int top, int left, int border, int barWidth, int barBgColor, int barColor, int barBorderColor
   ) {
      this.client = client;
      this.width = width;
      this.height = height;
      this.top = top;
      this.left = left;
      this.bottom = top + height;
      this.right = left + width;
      this.border = border;
      this.barWidth = barWidth;
      this.barLeft = this.right - barWidth;
      this.barBgColor = barBgColor;
      this.barColor = barColor;
      this.barBorderColor = barBorderColor;
   }

   protected abstract int getContentHeight();

   protected void drawBackground(GuiGraphics graphics, Tesselator tess, float partialTick) {
      if (this.client.level != null) {
         this.drawGradientRect(graphics, this.left, this.top, this.right, this.bottom, 0xC0101010, 0xD0101010);
      } else {
         graphics.fill(this.left, this.top, this.right, this.bottom, 0xFF202020);
      }
   }

   /** @param relativeY onde comeca o conteudo, ja com o deslocamento */
   protected abstract void drawPanel(GuiGraphics graphics, int entryRight, int relativeY, Tesselator tess, int mouseX, int mouseY);

   protected boolean clickPanel(double mouseX, double mouseY, int button) {
      return false;
   }

   private int getMaxScroll() {
      return this.getContentHeight() - (this.height - this.border);
   }

   private void applyScrollLimits() {
      this.scrollDistance = Mth.clamp(this.scrollDistance, 0.0F, Math.max(0, this.getMaxScroll()));
   }

   @Override
   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
      if (scrollY == 0.0) {
         return false;
      }
      this.scrollDistance = (float)(this.scrollDistance - scrollY * this.getScrollAmount());
      this.applyScrollLimits();
      return true;
   }

   protected int getScrollAmount() {
      return 20;
   }

   @Override
   public boolean isMouseOver(double mouseX, double mouseY) {
      return mouseX >= this.left && mouseX <= this.right && mouseY >= this.top && mouseY <= this.bottom;
   }

   @Override
   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (super.mouseClicked(mouseX, mouseY, button)) {
         return true;
      }
      boolean inside = this.isMouseOver(mouseX, mouseY);
      this.scrolling = button == 0 && inside && mouseX >= this.barLeft && mouseX < this.right;
      if (this.scrolling) {
         return true;
      }
      double contentY = mouseY - this.top + (int)this.scrollDistance - this.border;
      return inside && contentY >= 0.0 && this.clickPanel(mouseX - this.left, contentY, button);
   }

   @Override
   public boolean mouseReleased(double mouseX, double mouseY, int button) {
      if (super.mouseReleased(mouseX, mouseY, button)) {
         return true;
      }
      boolean wasScrolling = this.scrolling;
      this.scrolling = false;
      return wasScrolling;
   }

   private int getBarHeight() {
      int proportional = this.height * this.height / Math.max(1, this.getContentHeight());
      return Mth.clamp(proportional, Math.min(32, this.height), Math.max(Math.min(32, this.height), this.height - this.border * 2));
   }

   @Override
   public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
      if (!this.scrolling) {
         return false;
      }
      int track = Math.max(1, this.height - this.getBarHeight());
      this.scrollDistance = (float)(this.scrollDistance + this.getMaxScroll() * dragY / track);
      this.applyScrollLimits();
      return true;
   }

   @Override
   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      // o conteudo pode ter encolhido desde o ultimo deslocamento
      this.applyScrollLimits();
      Tesselator tess = Tesselator.getInstance();
      graphics.enableScissor(this.left, this.top, this.right, this.bottom);
      this.drawBackground(graphics, tess, partialTick);
      this.drawPanel(graphics, this.right, this.top + this.border - (int)this.scrollDistance, tess, mouseX, mouseY);

      int maxScroll = this.getMaxScroll();
      if (maxScroll > 0) {
         int barHeight = this.getBarHeight();
         int barTop = this.top + (int)(this.scrollDistance * (this.height - barHeight) / maxScroll);
         graphics.fill(this.barLeft, this.top, this.right, this.bottom, this.barBgColor);
         graphics.fill(this.barLeft, barTop, this.right, barTop + barHeight, this.barColor);
         graphics.fill(this.barLeft, barTop, this.right - 1, barTop + barHeight - 1, this.barBorderColor);
      }
      graphics.disableScissor();
   }

   protected void drawGradientRect(GuiGraphics graphics, int left, int top, int right, int bottom, int color1, int color2) {
      graphics.fillGradient(left, top, right, bottom, color1, color2);
   }

   @Override
   public List<? extends GuiEventListener> children() {
      return Collections.emptyList();
   }
}
