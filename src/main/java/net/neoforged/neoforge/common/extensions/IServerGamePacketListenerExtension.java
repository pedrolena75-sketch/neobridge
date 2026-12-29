package net.neoforged.neoforge.common.extensions;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBundlePacket;

public interface IServerGamePacketListenerExtension extends IServerCommonPacketListenerExtension {
   default void sendBundled(CustomPacketPayload... payloads) {
      this.sendBundled(Arrays.asList(payloads));
   }

   /** Todos no mesmo tick do cliente. */
   default void sendBundled(Iterable<CustomPacketPayload> payloads) {
      List<Packet<? super ClientGamePacketListener>> packets = new ArrayList<>();
      for (CustomPacketPayload payload : payloads) {
         packets.add(new ClientboundCustomPayloadPacket(payload));
      }

      this.send(new ClientboundBundlePacket(packets));
   }
}
