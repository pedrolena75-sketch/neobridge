package dev.neobridge.mixin.client.event;

import dev.neobridge.event.BridgeEventBus;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ReceivingLevelScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.LevelEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * O LevelEvent.Load e o LevelEvent.Unload so eram anunciados do lado do servidor, pelo ServerWorldEvents do Fabric.
 * Um mod que so trate do que se ve (mapas, HUDs, texturas por dimensao) nunca sabia que o mundo tinha mudado.
 * Aqui apanham-se os dois momentos do cliente: quando o jogo recebe um mundo e quando se sai dele.
 */
@Mixin(Minecraft.class)
public abstract class ClientLevelEventsMixin {
   @Shadow
   public ClientLevel level;

   @Inject(method = "setLevel", at = @At("TAIL"))
   private void neobridge$levelLoaded(ClientLevel level, ReceivingLevelScreen.Reason reason, CallbackInfo ci) {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (level != null && bus.hasListeners(LevelEvent.Load.class)) {
         bus.post(new LevelEvent.Load(level));
      }
   }

   @Inject(method = "disconnect(Lnet/minecraft/client/gui/screens/Screen;Z)V", at = @At("HEAD"))
   private void neobridge$levelUnloaded(Screen screen, boolean keepResourcePacks, CallbackInfo ci) {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (this.level != null && bus.hasListeners(LevelEvent.Unload.class)) {
         bus.post(new LevelEvent.Unload(this.level));
      }
   }
}
