package dev.neobridge.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import dev.neobridge.NeoModManager;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.client.gui.ModListScreen;
import net.neoforged.neoforge.client.gui.widget.ModsButton;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** O botao "Mods" do NeoForge no titulo e na pausa. Com o Mod Menu instalado fica o dele, que ja mostra estes mods. */
public final class ModsButtonMixins {
   private ModsButtonMixins() {
   }

   @Mixin(TitleScreen.class)
   public abstract static class Title extends Screen {
      private Title() {
         super(null);
      }

      @Unique
      private static boolean neobridge$ownButton() {
         return NeoModManager.hasMods() && !FabricLoader.getInstance().isModLoaded("modmenu");
      }

      @ModifyExpressionValue(method = "init", at = @At(value = "CONSTANT", args = "intValue=48"))
      private int neobridge$higher(int offset) {
         return neobridge$ownButton() ? 32 : offset;
      }

      @ModifyExpressionValue(method = "init", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/TitleScreen;createNormalMenuOptions(II)I"))
      private int neobridge$mods(int y) {
         if (!neobridge$ownButton()) {
            return y;
         }

         this.addRenderableWidget(new ModsButton(
            Button.builder(Component.translatable("fml.menu.mods"), button -> this.minecraft.setScreen(new ModListScreen(this))).pos(this.width / 2 - 100, y + 24).size(200, 20)
         ));
         return y + 24;
      }
   }

   @Mixin(PauseScreen.class)
   public abstract static class Pause extends Screen {
      private Pause() {
         super(null);
      }

      @Inject(method = "createPauseMenu", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;isLocalServer()Z"))
      private void neobridge$mods(CallbackInfo ci, @Local GridLayout.RowHelper rows) {
         if (NeoModManager.hasMods() && !FabricLoader.getInstance().isModLoaded("modmenu")) {
            rows.addChild(Button.builder(Component.translatable("fml.menu.mods"), button -> this.minecraft.setScreen(new ModListScreen(this))).width(204).build(), 2);
         }
      }
   }
}
