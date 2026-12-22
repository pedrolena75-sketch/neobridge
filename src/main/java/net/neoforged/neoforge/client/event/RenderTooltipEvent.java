package net.neoforged.neoforge.client.event;

import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipPositioner;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;

// Classes completas; o NeoBridge ainda nao dispara estes eventos no tooltip vanilla.
public abstract class RenderTooltipEvent extends Event {
   protected final ItemStack itemStack;
   protected final GuiGraphics graphics;
   protected int x;
   protected int y;
   protected Font font;
   protected final List<ClientTooltipComponent> components;

   protected RenderTooltipEvent(ItemStack itemStack, GuiGraphics graphics, int x, int y, Font font, List<ClientTooltipComponent> components) {
      this.itemStack = itemStack;
      this.graphics = graphics;
      this.components = List.copyOf(components);
      this.x = x;
      this.y = y;
      this.font = font;
   }

   public ItemStack getItemStack() {
      return this.itemStack;
   }

   public GuiGraphics getGraphics() {
      return this.graphics;
   }

   public List<ClientTooltipComponent> getComponents() {
      return this.components;
   }

   public int getX() {
      return this.x;
   }

   public int getY() {
      return this.y;
   }

   public Font getFont() {
      return this.font;
   }

   public static class Pre extends RenderTooltipEvent implements ICancellableEvent {
      private final int screenWidth;
      private final int screenHeight;
      private final ClientTooltipPositioner positioner;

      public Pre(
         ItemStack stack,
         GuiGraphics graphics,
         int x,
         int y,
         int screenWidth,
         int screenHeight,
         Font font,
         List<ClientTooltipComponent> components,
         ClientTooltipPositioner positioner
      ) {
         super(stack, graphics, x, y, font, components);
         this.screenWidth = screenWidth;
         this.screenHeight = screenHeight;
         this.positioner = positioner;
      }

      public int getScreenWidth() {
         return this.screenWidth;
      }

      public int getScreenHeight() {
         return this.screenHeight;
      }

      public ClientTooltipPositioner getTooltipPositioner() {
         return this.positioner;
      }

      public void setFont(Font fr) {
         this.font = fr;
      }

      public void setX(int x) {
         this.x = x;
      }

      public void setY(int y) {
         this.y = y;
      }
   }

   public static class Color extends RenderTooltipEvent {
      private final int originalBackground;
      private final int originalBorderStart;
      private final int originalBorderEnd;
      private int backgroundStart;
      private int backgroundEnd;
      private int borderStart;
      private int borderEnd;

      public Color(ItemStack stack, GuiGraphics graphics, int x, int y, Font fr, int background, int borderStart, int borderEnd, List<ClientTooltipComponent> components) {
         super(stack, graphics, x, y, fr, components);
         this.originalBackground = background;
         this.originalBorderStart = borderStart;
         this.originalBorderEnd = borderEnd;
         this.backgroundStart = background;
         this.backgroundEnd = background;
         this.borderStart = borderStart;
         this.borderEnd = borderEnd;
      }

      public int getBackgroundStart() {
         return this.backgroundStart;
      }

      public int getBackgroundEnd() {
         return this.backgroundEnd;
      }

      public void setBackground(int background) {
         this.backgroundStart = background;
         this.backgroundEnd = background;
      }

      public void setBackgroundStart(int backgroundStart) {
         this.backgroundStart = backgroundStart;
      }

      public void setBackgroundEnd(int backgroundEnd) {
         this.backgroundEnd = backgroundEnd;
      }

      public int getBorderStart() {
         return this.borderStart;
      }

      public int getBorderEnd() {
         return this.borderEnd;
      }

      public void setBorderStart(int borderStart) {
         this.borderStart = borderStart;
      }

      public void setBorderEnd(int borderEnd) {
         this.borderEnd = borderEnd;
      }

      public int getOriginalBackgroundStart() {
         return this.originalBackground;
      }

      public int getOriginalBackgroundEnd() {
         return this.originalBackground;
      }

      public int getOriginalBorderStart() {
         return this.originalBorderStart;
      }

      public int getOriginalBorderEnd() {
         return this.originalBorderEnd;
      }
   }
}
