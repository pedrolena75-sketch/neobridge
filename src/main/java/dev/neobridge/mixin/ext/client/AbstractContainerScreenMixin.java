package dev.neobridge.mixin.ext.client;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

// Getters publicos que o NeoForge adiciona a AbstractContainerScreen
@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin {
   @Shadow
   protected int leftPos;
   @Shadow
   protected int topPos;
   @Shadow
   protected int imageWidth;
   @Shadow
   protected int imageHeight;
   @Shadow
   protected Slot hoveredSlot;
   public int slotColor = -2130706433;

   public int getGuiLeft() {
      return this.leftPos;
   }

   public int getGuiTop() {
      return this.topPos;
   }

   public int getXSize() {
      return this.imageWidth;
   }

   public int getYSize() {
      return this.imageHeight;
   }

   public Slot getSlotUnderMouse() {
      return this.hoveredSlot;
   }

   public int getSlotColor(int index) {
      return this.slotColor;
   }

   /** O quadrado por cima da casa apontada, com a cor que o ecra do mod quis. */
   @com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation(
      method = "render",
      at = @org.spongepowered.asm.mixin.injection.At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;renderSlotHighlight(Lnet/minecraft/client/gui/GuiGraphics;III)V")
   )
   private void neobridge$highlight(
      net.minecraft.client.gui.GuiGraphics graphics, int x, int y, int z, com.llamalad7.mixinextras.injector.wrapoperation.Operation<Void> original
   ) {
      int color = this.getSlotColor(this.hoveredSlot == null ? 0 : this.hoveredSlot.index);
      if (color == -2130706433) {
         original.call(graphics, x, y, z);
      } else {
         graphics.fillGradient(net.minecraft.client.renderer.RenderType.guiOverlay(), x, y, x + 16, y + 16, color, color, z);
      }
   }
}
