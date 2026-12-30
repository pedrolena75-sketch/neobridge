package net.neoforged.neoforge.network.payload;

import java.util.function.BiConsumer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.event.network.CustomPayloadEvent;
import net.neoforged.neoforge.network.ChannelBuildable;

public interface PayloadFlow<BUF extends FriendlyByteBuf, BASE extends CustomPacketPayload>
   extends PayloadProtocol<BUF, BASE>, ChannelBuildable<CustomPacketPayload> {
   <MSG extends BASE> PayloadFlow<BUF, BASE> add(
      CustomPacketPayload.Type<MSG> type, StreamCodec<BUF, MSG> codec, BiConsumer<MSG, CustomPayloadEvent.Context> handler
   );

   /** O mesmo na thread do jogo, e o pacote fica dado como tratado. */
   default <MSG extends BASE> PayloadFlow<BUF, BASE> addMain(
      CustomPacketPayload.Type<MSG> type, StreamCodec<BUF, MSG> codec, BiConsumer<MSG, CustomPayloadEvent.Context> handler
   ) {
      return this.add(type, codec, (message, context) -> {
         context.enqueueWork(() -> handler.accept(message, context));
         context.setPacketHandled(true);
      });
   }
}
