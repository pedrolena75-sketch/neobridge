package dev.neobridge.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** O NeoForge parte o renderPlayerHealth num metodo por barra, e os mixins dos mods injetam neles (o GlitchCore na comida). */
@Mixin(Gui.class)
public abstract class HudLevelsMixin {
   @Unique
   private Runnable neobridge$bar;
   @Unique
   private Runnable neobridge$armor;

   @Unique
   private void renderHealthLevel(GuiGraphics graphics) {
      this.neobridge$bar.run();
   }

   @WrapOperation(
      method = "renderPlayerHealth",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;renderHearts(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/entity/player/Player;IIIIFIIIZ)V")
   )
   private void neobridge$health(Gui self, GuiGraphics graphics, Player player, int x, int y, int height, int regen, float max, int health, int display, int absorption, boolean blink, Operation<Void> original) {
      this.neobridge$bar = () -> original.call(self, graphics, player, x, y, height, regen, max, health, display, absorption, blink);
      dev.neobridge.client.GuiLayerBridge.vanilla(net.neoforged.neoforge.client.gui.VanillaGuiLayers.PLAYER_HEALTH, graphics, () -> this.renderHealthLevel(graphics));
      if (this.neobridge$armor != null) {
         this.neobridge$bar = this.neobridge$armor;
         dev.neobridge.client.GuiLayerBridge.vanilla(net.neoforged.neoforge.client.gui.VanillaGuiLayers.ARMOR_LEVEL, graphics, () -> this.renderArmorLevel(graphics));
         this.neobridge$armor = null;
      }
   }

   @Unique
   private void renderArmorLevel(GuiGraphics graphics) {
      this.neobridge$bar.run();
   }

   @WrapOperation(
      method = "renderPlayerHealth",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;renderArmor(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/entity/player/Player;IIII)V")
   )
   private void neobridge$armor(GuiGraphics graphics, Player player, int y, int rows, int height, int x, Operation<Void> original) {
      // a vanilla desenha a armadura antes dos coracoes, o NeoForge depois: os mods somam as alturas por essa ordem
      this.neobridge$armor = () -> original.call(graphics, player, y, rows, height, x);
   }

   @Unique
   private void renderFoodLevel(GuiGraphics graphics) {
      this.neobridge$bar.run();
   }

   @WrapOperation(
      method = "renderPlayerHealth",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;renderFood(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/entity/player/Player;II)V")
   )
   private void neobridge$food(Gui self, GuiGraphics graphics, Player player, int y, int x, Operation<Void> original) {
      this.neobridge$bar = () -> original.call(self, graphics, player, y, x);
      dev.neobridge.client.GuiLayerBridge.vanilla(net.neoforged.neoforge.client.gui.VanillaGuiLayers.FOOD_LEVEL, graphics, () -> this.renderFoodLevel(graphics));
   }

   @Unique
   private void renderAirLevel(GuiGraphics graphics) {
      this.neobridge$bar.run();
   }

   @WrapOperation(
      method = "renderPlayerHealth",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;renderAirBubbles(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/entity/player/Player;III)V")
   )
   private void neobridge$air(Gui self, GuiGraphics graphics, Player player, int vehicle, int y, int x, Operation<Void> original) {
      this.neobridge$bar = () -> original.call(self, graphics, player, vehicle, y, x);
      dev.neobridge.client.GuiLayerBridge.vanilla(net.neoforged.neoforge.client.gui.VanillaGuiLayers.AIR_LEVEL, graphics, () -> this.renderAirLevel(graphics));
   }
}
