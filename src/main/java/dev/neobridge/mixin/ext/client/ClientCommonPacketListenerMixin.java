package dev.neobridge.mixin.ext.client;

import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ClientCommonPacketListenerImpl.class)
public abstract class ClientCommonPacketListenerMixin {
   @Shadow
   public abstract void send(Packet<?> packet);

   public void send(CustomPacketPayload payload) {
      this.send(new ServerboundCustomPayloadPacket(payload));
   }
}
