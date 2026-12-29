package dev.neobridge.mixin.client;

import dev.neobridge.client.GuiLayerBridge;
import dev.neobridge.event.BridgeEventBus;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Gui.class})
public abstract class GuiRenderMixin implements dev.neobridge.compat.client.HudHeights {
   // altura ja ocupada a esquerda e a direita da hotbar: os mods desenham por cima disto e somam a sua parte
   public int leftHeight = 39;
   public int rightHeight = 39;

   @Shadow
   protected abstract LivingEntity getPlayerVehicleWithHealth();

   @Shadow
   protected abstract int getVehicleMaxHearts(LivingEntity vehicle);

   @Override
   public int neobridge$leftHeight() {
      return this.leftHeight;
   }

   @Override
   public int neobridge$rightHeight() {
      return this.rightHeight;
   }

   @Inject(
      method = {"render"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void neobridge$renderPre(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
      this.leftHeight = 39;
      this.rightHeight = 39;
      GuiLayerBridge.begin();
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (bus.hasListeners(RenderGuiEvent.Pre.class) && bus.post(new RenderGuiEvent.Pre(graphics, delta)).isCanceled()) {
         ci.cancel();
      }
   }

   @Inject(
      method = {"render"},
      at = {@At("TAIL")}
   )
   private void neobridge$renderPost(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
      GuiLayerBridge.finish(graphics);
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (bus.hasListeners(RenderGuiEvent.Post.class)) {
         bus.post(new RenderGuiEvent.Post(graphics, delta));
      }
   }

   /** Como no NeoForge: a altura cresce com cada barra desenhada, e uma que um mod cancela nao conta. */
   @Override
   public void neobridge$occupy(net.minecraft.resources.ResourceLocation layer) {
      int vehicleRows = Mth.positiveCeilDiv(this.getVehicleMaxHearts(this.getPlayerVehicleWithHealth()), 10);
      if (layer == VanillaGuiLayers.VEHICLE_HEALTH) {
         this.rightHeight += vehicleRows * 10;
      } else if (Minecraft.getInstance().getCameraEntity() instanceof Player player) {
         if (layer == VanillaGuiLayers.PLAYER_HEALTH) {
            float maxHealth = Math.max((float)player.getAttributeValue(Attributes.MAX_HEALTH), player.getHealth());
            int rows = Mth.ceil((maxHealth + Mth.ceil(player.getAbsorptionAmount())) / 2.0F / 10.0F);
            this.leftHeight += 10 + (rows - 1) * Math.max(10 - (rows - 2), 3);
         } else if (layer == VanillaGuiLayers.ARMOR_LEVEL && player.getArmorValue() > 0) {
            this.leftHeight += 10;
         } else if (layer == VanillaGuiLayers.FOOD_LEVEL && vehicleRows == 0) {
            this.rightHeight += 10;
         } else if (layer == VanillaGuiLayers.AIR_LEVEL && (player.isEyeInFluid(FluidTags.WATER) || player.getAirSupply() < player.getMaxAirSupply())) {
            this.rightHeight += 10;
         }
      }
   }
}
