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
}
