package dev.neobridge.mixin.client;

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
      this.neobridge$measureHud();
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
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (bus.hasListeners(RenderGuiEvent.Post.class)) {
         bus.post(new RenderGuiEvent.Post(graphics, delta));
      }
   }

   /** O NeoForge soma estas alturas enquanto desenha cada barra; aqui as barras vanilla sao medidas de uma vez. */
   @Unique
   private void neobridge$measureHud() {
      this.leftHeight = 39;
      this.rightHeight = 39;
      Minecraft minecraft = Minecraft.getInstance();
      int vehicleRows = Mth.positiveCeilDiv(this.getVehicleMaxHearts(this.getPlayerVehicleWithHealth()), 10);
      if (minecraft.gameMode != null && minecraft.gameMode.canHurtPlayer() && minecraft.getCameraEntity() instanceof Player player) {
         float maxHealth = Math.max((float)player.getAttributeValue(Attributes.MAX_HEALTH), player.getHealth());
         int rows = Mth.ceil((maxHealth + Mth.ceil(player.getAbsorptionAmount())) / 2.0F / 10.0F);
         this.leftHeight += 10 + (rows - 1) * Math.max(10 - (rows - 2), 3);
         if (player.getArmorValue() > 0) {
            this.leftHeight += 10;
         }

         this.rightHeight += Math.max(vehicleRows, 1) * 10; // os coracoes da montada tomam o lugar da comida
         if (player.isEyeInFluid(FluidTags.WATER) || player.getAirSupply() < player.getMaxAirSupply()) {
            this.rightHeight += 10;
         }
      } else {
         this.rightHeight += vehicleRows * 10;
      }
   }
}
