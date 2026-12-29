package dev.neobridge.mixin.ext;

import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(CustomPacketPayload.class)
public interface CustomPacketPayloadMixin {
   default ClientboundCustomPayloadPacket toVanillaClientbound() {
      return new ClientboundCustomPayloadPacket((CustomPacketPayload)this);
   }

   default ServerboundCustomPayloadPacket toVanillaServerbound() {
      return new ServerboundCustomPayloadPacket((CustomPacketPayload)this);
   }
}
