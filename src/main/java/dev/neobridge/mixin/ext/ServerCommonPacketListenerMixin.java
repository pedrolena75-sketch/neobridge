package dev.neobridge.mixin.ext;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ServerCommonPacketListenerImpl.class)
public abstract class ServerCommonPacketListenerMixin {
   @Shadow
   public abstract void send(Packet<?> packet);

   public void send(CustomPacketPayload payload) {
      this.send(new ClientboundCustomPayloadPacket(payload));
   }
}
