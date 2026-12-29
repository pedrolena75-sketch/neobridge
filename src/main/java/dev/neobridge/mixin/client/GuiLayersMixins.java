package dev.neobridge.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.neobridge.client.GuiLayers;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.neoforged.neoforge.client.extensions.IMinecraftExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Ecras em camadas do NeoForge (ver {@link GuiLayers}). */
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
         if (GuiLayers.any() && minecraft.screen == (Object)this) {
            GuiLayers.pop(minecraft);
         } else {
            original.call(minecraft, next);
         }
      }
   }

   @Mixin(Minecraft.class)
   public abstract static class $Game implements IMinecraftExtension {
      @Inject(method = "setScreen", at = @At("HEAD"))
      private void neobridge$clearLayers(Screen screen, CallbackInfo ci) {
         GuiLayers.clear();
      }

      @Inject(method = "resizeDisplay", at = @At("TAIL"))
      private void neobridge$resizeLayers(CallbackInfo ci) {
         Minecraft self = (Minecraft)(Object)this;
         GuiLayers.resize(self, self.getWindow().getGuiScaledWidth(), self.getWindow().getGuiScaledHeight());
      }

      @Override
      public void pushGuiLayer(Screen screen) {
         GuiLayers.push((Minecraft)(Object)this, screen);
      }

      @Override
      public void popGuiLayer() {
         GuiLayers.pop((Minecraft)(Object)this);
      }

      @Override
      public Locale getLocale() {
         String[] code = ((Minecraft)(Object)this).getLanguageManager().getSelected().split("_", 2);
         return code.length == 1 ? Locale.of(code[0]) : Locale.of(code[0], code[1].toUpperCase(Locale.ROOT));
      }
   }

   @Mixin(GameRenderer.class)
   public abstract static class $Render {
      @WrapOperation(
         method = "render",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;renderWithTooltip(Lnet/minecraft/client/gui/GuiGraphics;IIF)V")
      )
      private void neobridge$layers(Screen screen, GuiGraphics graphics, int mouseX, int mouseY, float partialTick, Operation<Void> original) {
         if (GuiLayers.any()) {
            GuiLayers.renderBelow(graphics, (below, mouse) -> original.call(below, graphics, mouse, mouse, partialTick));
         }

         original.call(screen, graphics, mouseX, mouseY, partialTick);
      }
   }
}
