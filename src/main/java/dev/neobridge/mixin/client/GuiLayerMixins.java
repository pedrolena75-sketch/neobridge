package dev.neobridge.mixin.client;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.neobridge.client.GuiLayerBridge;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.BossHealthOverlay;
import net.minecraft.client.gui.components.DebugScreenOverlay;
import net.minecraft.client.gui.components.SubtitleOverlay;
import net.minecraft.client.gui.components.spectator.SpectatorGui;
import net.minecraft.world.entity.PlayerRideableJumping;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Cada metodo que a vanilla usa para uma parte do HUD e uma camada do NeoForge; as barras estao no HudLevelsMixin. */
public final class GuiLayerMixins {
   private GuiLayerMixins() {
   }

   @Mixin(Gui.class)
   public abstract static class Layers {
      @WrapMethod(method = "renderCameraOverlays")
      private void neobridge$cameraOverlays(GuiGraphics graphics, DeltaTracker delta, Operation<Void> original) {
         GuiLayerBridge.vanilla(VanillaGuiLayers.CAMERA_OVERLAYS, graphics, () -> original.call(graphics, delta));
      }

      @WrapMethod(method = "renderCrosshair")
      private void neobridge$crosshair(GuiGraphics graphics, DeltaTracker delta, Operation<Void> original) {
         GuiLayerBridge.vanilla(VanillaGuiLayers.CROSSHAIR, graphics, () -> original.call(graphics, delta));
      }

      @Unique
      private Runnable neobridge$hotbar;

      /** Com o nome do NeoForge: ha mixins de mods que injetam aqui (o Inventory Profiles Next). */
      private void renderHotbar(GuiGraphics graphics, DeltaTracker delta) {
         this.neobridge$hotbar.run();
      }

      @WrapMethod(method = "renderItemHotbar")
      private void neobridge$itemHotbar(GuiGraphics graphics, DeltaTracker delta, Operation<Void> original) {
         this.neobridge$hotbar = () -> original.call(graphics, delta);
         GuiLayerBridge.vanilla(VanillaGuiLayers.HOTBAR, graphics, () -> this.renderHotbar(graphics, delta));
      }

      @WrapMethod(method = "renderExperienceLevel")
      private void neobridge$experienceLevel(GuiGraphics graphics, DeltaTracker delta, Operation<Void> original) {
         GuiLayerBridge.vanilla(VanillaGuiLayers.EXPERIENCE_LEVEL, graphics, () -> original.call(graphics, delta));
      }

      @WrapMethod(method = "renderEffects")
      private void neobridge$effects(GuiGraphics graphics, DeltaTracker delta, Operation<Void> original) {
         GuiLayerBridge.vanilla(VanillaGuiLayers.EFFECTS, graphics, () -> original.call(graphics, delta));
      }

      @WrapMethod(method = "renderSleepOverlay")
      private void neobridge$sleepOverlay(GuiGraphics graphics, DeltaTracker delta, Operation<Void> original) {
         GuiLayerBridge.vanilla(VanillaGuiLayers.SLEEP_OVERLAY, graphics, () -> original.call(graphics, delta));
      }

      @WrapMethod(method = "renderDemoOverlay")
      private void neobridge$demoOverlay(GuiGraphics graphics, DeltaTracker delta, Operation<Void> original) {
         GuiLayerBridge.vanilla(VanillaGuiLayers.DEMO_OVERLAY, graphics, () -> original.call(graphics, delta));
      }

      @WrapMethod(method = "renderScoreboardSidebar")
      private void neobridge$scoreboardSidebar(GuiGraphics graphics, DeltaTracker delta, Operation<Void> original) {
         GuiLayerBridge.vanilla(VanillaGuiLayers.SCOREBOARD_SIDEBAR, graphics, () -> original.call(graphics, delta));
      }

      @WrapMethod(method = "renderOverlayMessage")
      private void neobridge$overlayMessage(GuiGraphics graphics, DeltaTracker delta, Operation<Void> original) {
         GuiLayerBridge.vanilla(VanillaGuiLayers.OVERLAY_MESSAGE, graphics, () -> original.call(graphics, delta));
      }

      @WrapMethod(method = "renderTitle")
      private void neobridge$title(GuiGraphics graphics, DeltaTracker delta, Operation<Void> original) {
         GuiLayerBridge.vanilla(VanillaGuiLayers.TITLE, graphics, () -> original.call(graphics, delta));
      }

      @WrapMethod(method = "renderChat")
      private void neobridge$chat(GuiGraphics graphics, DeltaTracker delta, Operation<Void> original) {
         GuiLayerBridge.vanilla(VanillaGuiLayers.CHAT, graphics, () -> original.call(graphics, delta));
      }

      @WrapMethod(method = "renderTabList")
      private void neobridge$tabList(GuiGraphics graphics, DeltaTracker delta, Operation<Void> original) {
         GuiLayerBridge.vanilla(VanillaGuiLayers.TAB_LIST, graphics, () -> original.call(graphics, delta));
      }

      @WrapMethod(method = "renderSavingIndicator")
      private void neobridge$savingIndicator(GuiGraphics graphics, DeltaTracker delta, Operation<Void> original) {
         GuiLayerBridge.vanilla(VanillaGuiLayers.SAVING_INDICATOR, graphics, () -> original.call(graphics, delta));
      }

      @WrapMethod(method = "renderJumpMeter")
      private void neobridge$jumpMeter(PlayerRideableJumping mount, GuiGraphics graphics, int x, Operation<Void> original) {
         GuiLayerBridge.vanilla(VanillaGuiLayers.JUMP_METER, graphics, () -> original.call(mount, graphics, x));
      }

      @WrapMethod(method = "renderExperienceBar")
      private void neobridge$experienceBar(GuiGraphics graphics, int x, Operation<Void> original) {
         GuiLayerBridge.vanilla(VanillaGuiLayers.EXPERIENCE_BAR, graphics, () -> original.call(graphics, x));
      }

      @WrapMethod(method = "renderVehicleHealth")
      private void neobridge$vehicleHealth(GuiGraphics graphics, Operation<Void> original) {
         GuiLayerBridge.vanilla(VanillaGuiLayers.VEHICLE_HEALTH, graphics, () -> original.call(graphics));
      }

      @WrapMethod(method = "renderSelectedItemName")
      private void neobridge$selectedItemName(GuiGraphics graphics, Operation<Void> original) {
         GuiLayerBridge.vanilla(VanillaGuiLayers.SELECTED_ITEM_NAME, graphics, () -> original.call(graphics));
      }

      @WrapOperation(method = "renderHotbarAndDecorations", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/spectator/SpectatorGui;renderHotbar(Lnet/minecraft/client/gui/GuiGraphics;)V"))
      private void neobridge$spectatorHotbar(SpectatorGui spectator, GuiGraphics graphics, Operation<Void> original) {
         this.neobridge$hotbar = () -> original.call(spectator, graphics);
         GuiLayerBridge.vanilla(VanillaGuiLayers.HOTBAR, graphics, () -> this.renderHotbar(graphics, Minecraft.getInstance().getDeltaTracker()));
      }

      @WrapOperation(method = "renderHotbarAndDecorations", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/components/spectator/SpectatorGui;renderTooltip(Lnet/minecraft/client/gui/GuiGraphics;)V"))
      private void neobridge$spectatorTooltip(SpectatorGui spectator, GuiGraphics graphics, Operation<Void> original) {
         GuiLayerBridge.vanilla(VanillaGuiLayers.SPECTATOR_TOOLTIP, graphics, () -> original.call(spectator, graphics));
      }
   }

   @Mixin(BossHealthOverlay.class)
   public abstract static class BossHealth {
      @WrapMethod(method = "render")
      private void neobridge$layer(GuiGraphics graphics, Operation<Void> original) {
         GuiLayerBridge.vanilla(VanillaGuiLayers.BOSS_OVERLAY, graphics, () -> original.call(graphics));
      }
   }

   @Mixin(DebugScreenOverlay.class)
   public abstract static class Debug {
      @WrapMethod(method = "render")
      private void neobridge$layer(GuiGraphics graphics, Operation<Void> original) {
         GuiLayerBridge.vanilla(VanillaGuiLayers.DEBUG_OVERLAY, graphics, () -> original.call(graphics));
      }
   }

   @Mixin(SubtitleOverlay.class)
   public abstract static class Subtitle {
      @WrapMethod(method = "render")
      private void neobridge$layer(GuiGraphics graphics, Operation<Void> original) {
         GuiLayerBridge.vanilla(VanillaGuiLayers.SUBTITLE_OVERLAY, graphics, () -> original.call(graphics));
      }
   }
}
