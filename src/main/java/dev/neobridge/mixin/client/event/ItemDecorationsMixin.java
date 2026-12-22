package dev.neobridge.mixin.client.event;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.ItemDecoratorHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphics.class)
public abstract class ItemDecorationsMixin {
   @Inject(method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V", at = @At("TAIL"))
   private void neobridge$decorations(Font font, ItemStack stack, int x, int y, String text, CallbackInfo ci) {
      if (!stack.isEmpty()) {
         ItemDecoratorHandler.of(stack).render((GuiGraphics)(Object)this, font, stack, x, y);
      }
   }
}
