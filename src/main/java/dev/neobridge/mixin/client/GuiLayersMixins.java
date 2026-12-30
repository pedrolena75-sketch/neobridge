package dev.neobridge.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.neoforged.neoforge.client.ClientHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Ecras em camadas do NeoForge (pushGuiLayer/popGuiLayer): fechar volta ao de baixo, que continua desenhado. */
public final class GuiLayersMixins {
   private GuiLayersMixins() {
   }

   @Mixin(Screen.class)
   public abstract static class $Close {
      @WrapOperation(
         method = "onClose",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;setScreen(Lnet/minecraft/client/gui/screens/Screen;)V")
      )
      private void neobridge$popLayer(Minecraft minecraft, Screen next, Operation<Void> original) {
         ClientHooks.popGuiLayer(minecraft);
      }
   }

   @Mixin(Minecraft.class)
   public abstract static class $Game {
      @Inject(method = "setScreen", at = @At("HEAD"))
      private void neobridge$clearLayers(Screen screen, CallbackInfo ci) {
         ClientHooks.clearGuiLayers((Minecraft)(Object)this);
      }

      @Inject(method = "resizeDisplay", at = @At("TAIL"))
      private void neobridge$resizeLayers(CallbackInfo ci) {
         Minecraft self = (Minecraft)(Object)this;
         ClientHooks.resizeGuiLayers(self, self.getWindow().getGuiScaledWidth(), self.getWindow().getGuiScaledHeight());
      }
   }

   @Mixin(GameRenderer.class)
   public abstract static class $Render {
      @WrapOperation(
         method = "render",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;renderWithTooltip(Lnet/minecraft/client/gui/GuiGraphics;IIF)V")
      )
      private void neobridge$layers(Screen screen, GuiGraphics graphics, int mouseX, int mouseY, float partialTick, Operation<Void> original) {
         ClientHooks.neobridge$drawTop = () -> original.call(screen, graphics, mouseX, mouseY, partialTick);
         try {
            this.neobridge$drawScreen(screen, graphics, mouseX, mouseY, partialTick);
         } finally {
            ClientHooks.neobridge$drawTop = null;
         }
      }

      /** A parte: e aqui que ficam os mixins dos mods que procuram esta chamada no GameRenderer (ver MixinTargets.MOVED_BODIES). */
      @Unique
      private void neobridge$drawScreen(Screen screen, GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
         ClientHooks.drawScreen(screen, graphics, mouseX, mouseY, partialTick);
      }
   }
}
