package dev.neobridge.mixin.client.event;

import dev.neobridge.event.BridgeEventBus;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * O mesmo que o EntityJoinMixin faz no servidor: postar antes de a entidade entrar, para que cancelar a mantenha
 * fora do mundo. No cliente todas as entidades passam por aqui, o proprio jogador incluido.
 */
@Mixin(ClientLevel.class)
public abstract class ClientEntityJoinMixin {
   @Inject(method = "addEntity", at = @At("HEAD"), cancellable = true)
   private void neobridge$joining(Entity entity, CallbackInfo ci) {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      if (bus.hasListeners(EntityJoinLevelEvent.class)
         && bus.post(new EntityJoinLevelEvent(entity, (ClientLevel)(Object)this, false)).isCanceled()) {
         ci.cancel();
      }
   }
}
