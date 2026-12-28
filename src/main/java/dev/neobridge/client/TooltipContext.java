package dev.neobridge.client;

import dev.neobridge.event.BridgeEventBus;
import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;
import net.neoforged.neoforge.common.NeoForge;

/** O tooltip que se esta a desenhar: o vanilla so passa o texto, e os eventos do NeoForge querem saber de que item e. */
public final class TooltipContext {
   private static final int BACKGROUND = 0xF0100010;
   private static final int BORDER_TOP = 0x505000FF;
   private static final int BORDER_BOTTOM = 0x5028007F;
   private static ItemStack stack = ItemStack.EMPTY;
   private static Font font;
   private static List<ClientTooltipComponent> components;
   private static int mouseX;
   private static int mouseY;

   private TooltipContext() {
   }

   public static ItemStack stack() {
      return stack;
   }

   /** Desenha com este item como dono do tooltip. */
   public static void with(ItemStack owner, Runnable draw) {
      ItemStack previous = stack;
      stack = owner;
      try {
         draw.run();
      } finally {
         stack = previous;
      }
   }

   public static void draw(Font tooltipFont, List<ClientTooltipComponent> lines, int x, int y, Runnable draw) {
      font = tooltipFont;
      components = lines;
      mouseX = x;
      mouseY = y;
      try {
         draw.run();
      } finally {
         components = null;
      }
   }

   /** @return true se um mod mudou as cores e o fundo ja foi desenhado aqui */
   public static boolean drawBackground(GuiGraphics graphics, int x, int y, int width, int height, int z) {
      if (components == null || !((BridgeEventBus)NeoForge.EVENT_BUS).hasListeners(RenderTooltipEvent.Color.class)) {
         return false;
      }

      RenderTooltipEvent.Color colors = NeoForge.EVENT_BUS
         .post(new RenderTooltipEvent.Color(stack, graphics, mouseX, mouseY, font, BACKGROUND, BORDER_TOP, BORDER_BOTTOM, components));
      if (colors.getBackgroundStart() == BACKGROUND
         && colors.getBackgroundEnd() == BACKGROUND
         && colors.getBorderStart() == BORDER_TOP
         && colors.getBorderEnd() == BORDER_BOTTOM) {
         return false;
      }

      drawBackground(
         graphics, x, y, width, height, z, colors.getBackgroundStart(), colors.getBackgroundEnd(), colors.getBorderStart(), colors.getBorderEnd()
      );
      return true;
   }

   public static void drawBackground(
      GuiGraphics graphics, int x, int y, int width, int height, int z, int backgroundTop, int backgroundBottom, int borderTop, int borderBottom
   ) {
      int left = x - 3;
      int top = y - 3;
      int right = x + width + 3;
      int bottom = y + height + 3;
      graphics.fillGradient(left, top - 1, right, top, z, backgroundTop, backgroundTop);
      graphics.fillGradient(left, bottom, right, bottom + 1, z, backgroundBottom, backgroundBottom);
      graphics.fillGradient(left - 1, top, right + 1, bottom, z, backgroundTop, backgroundBottom);
      graphics.fillGradient(left, top + 1, left + 1, bottom - 1, z, borderTop, borderBottom);
      graphics.fillGradient(right - 1, top + 1, right, bottom - 1, z, borderTop, borderBottom);
      graphics.fillGradient(left, top, right, top + 1, z, borderTop, borderTop);
      graphics.fillGradient(left, bottom - 1, right, bottom, z, borderBottom, borderBottom);
   }
}
