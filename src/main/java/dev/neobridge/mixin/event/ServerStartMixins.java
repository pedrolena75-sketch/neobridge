package dev.neobridge.mixin.event;

import net.minecraft.network.Connection;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.CommonListenerCookie;
import net.minecraft.server.players.PlayerList;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** O servidor a arrancar e um jogador a entrar, no mesmo momento que no NeoForge. */
public final class ServerStartMixins {
   private ServerStartMixins() {
   }

   @Mixin(MinecraftServer.class)
   public abstract static class $Worlds {
      @Inject(method = "loadLevel", at = @At("HEAD"))
      private void neobridge$aboutToStart(CallbackInfo ci) {
         NeoForge.EVENT_BUS.post(new ServerAboutToStartEvent((MinecraftServer)(Object)this));
      }
   }

   /** O JOIN do Fabric corre antes de o jogador estar no mundo e na lista: quem o procurasse nao o achava. */
   @Mixin(PlayerList.class)
   public abstract static class $LoggedIn {
      @Inject(method = "placeNewPlayer", at = @At("TAIL"))
      private void neobridge$loggedIn(Connection connection, ServerPlayer player, CommonListenerCookie cookie, CallbackInfo ci) {
         NeoForge.EVENT_BUS.post(new PlayerEvent.PlayerLoggedInEvent(player));
      }
   }
}
