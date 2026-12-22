package dev.neobridge.mixin;

import dev.neobridge.NeoBridge;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.common.extensions.IEntityExtension;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Como o NeoForge: logo a seguir ao pacote de spawn, no mesmo bundle, vao os pacotes de IEntityExtension.sendPairingData
 * (os dados de IEntityWithComplexSpawn, por omissao). Sem eles as contraptions do Create chegavam ao cliente sem a
 * estrutura e desapareciam: moinhos, brocas e comboios ficavam invisiveis.
 */
@Mixin(ServerEntity.class)
abstract class ServerEntityPairingMixin {
   @Shadow
   @Final
   private Entity entity;

   @SuppressWarnings({"unchecked", "rawtypes"})
   @Inject(
      method = "sendPairingData",
      at = @At(value = "INVOKE", target = "Ljava/util/function/Consumer;accept(Ljava/lang/Object;)V", ordinal = 0, shift = At.Shift.AFTER)
   )
   private void neobridge$pairingPayloads(ServerPlayer player, Consumer<Packet<ClientGamePacketListener>> consumer, CallbackInfo ci) {
      try {
         ((IEntityExtension)this.entity).sendPairingData(player, payload -> consumer.accept((Packet)ServerPlayNetworking.createS2CPacket(payload)));
      } catch (RuntimeException e) {
         NeoBridge.LOG.error("Dados de spawn de {} nao enviados", this.entity, e);
      }
   }
}
