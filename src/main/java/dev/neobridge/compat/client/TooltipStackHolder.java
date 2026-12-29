package dev.neobridge.compat.client;

import net.minecraft.world.item.ItemStack;

/** O GuiGraphics.tooltipStack do NeoForge: o item da dica que se esta a desenhar. */
public interface TooltipStackHolder {
   ItemStack neobridge$tooltipStack();

   void neobridge$setTooltipStack(ItemStack stack);
}
