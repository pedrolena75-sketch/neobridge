package dev.neobridge.mixin.client.event;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ClientboundRespawnPacket;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.common.NeoForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
   @Unique
   private LocalPlayer neobridge$oldPlayer;

   // No 1.21.4 o servidor ja nao manda as receitas ao cliente e o NeoForge trocou o RecipesUpdatedEvent pelo
   // RecipesReceivedEvent, alimentado por um pacote seu (OnDatapackSyncEvent.sendRecipes).
   // falta: esse pacote; ate la nenhum dos dois eventos corre no cliente.

   @Inject(method = "handleRespawn", at = @At("HEAD"))
   private void neobridge$beforeRespawn(ClientboundRespawnPacket packet, CallbackInfo ci) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.isSameThread()) {
         this.neobridge$oldPlayer = minecraft.player;
      }
   }

   @Inject(method = "handleRespawn", at = @At("TAIL"))
   private void neobridge$afterRespawn(ClientboundRespawnPacket packet, CallbackInfo ci) {
      Minecraft minecraft = Minecraft.getInstance();
      LocalPlayer old = this.neobridge$oldPlayer;
      this.neobridge$oldPlayer = null;
      if (old != null && minecraft.player != null) {
         NeoForge.EVENT_BUS
            .post(new ClientPlayerNetworkEvent.Clone(minecraft.gameMode, old, minecraft.player, ((ClientPacketListener)(Object)this).getConnection()));
      }
   }
}
