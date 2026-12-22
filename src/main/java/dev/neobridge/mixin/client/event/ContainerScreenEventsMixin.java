package dev.neobridge.mixin.client.event;

import dev.neobridge.event.BridgeEventBus;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.neoforged.neoforge.client.event.ContainerScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * ContainerScreenEvent.Render.Background/Foreground: o que os mods desenham por baixo e por cima dos itens de um
 * ecra com slots (barras, molduras, cores de raridade). Os pontos sao os mesmos do NeoForge: logo a seguir ao
 * renderBg (coordenadas do ecra) e logo a seguir ao renderLabels (matriz ja no canto do GUI).
 */
@Mixin(AbstractContainerScreen.class)
public abstract class ContainerScreenEventsMixin {
   @Inject(
      method = "renderBackground",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;renderBg(Lnet/minecraft/client/gui/GuiGraphics;FII)V",
         shift = At.Shift.AFTER
      )
   )
   private void neobridge$background(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (bus.hasListeners(ContainerScreenEvent.Render.Background.class)) {
         // push/pop para um listener distraido nao deixar a matriz torta para o resto do ecra
         graphics.pose().pushPose();
         bus.post(new ContainerScreenEvent.Render.Background((AbstractContainerScreen<?>)(Object)this, graphics, mouseX, mouseY));
         graphics.pose().popPose();
      }
   }

   @Inject(
      method = "render",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;renderLabels(Lnet/minecraft/client/gui/GuiGraphics;II)V",
         shift = At.Shift.AFTER
      )
   )
   private void neobridge$foreground(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (bus.hasListeners(ContainerScreenEvent.Render.Foreground.class)) {
         graphics.pose().pushPose();
         bus.post(new ContainerScreenEvent.Render.Foreground((AbstractContainerScreen<?>)(Object)this, graphics, mouseX, mouseY));
         graphics.pose().popPose();
      }
   }
}
