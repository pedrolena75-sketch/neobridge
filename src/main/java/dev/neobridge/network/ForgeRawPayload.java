package dev.neobridge.network;

import io.netty.buffer.Unpooled;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * O corpo de um pacote de um canal do Forge: bytes crus, sem estrutura nenhuma. Os canais do Forge sao assim — quem
 * escreve e quem le e o mod, e o jogo so transporta —, enquanto o Fabric quer um tipo por pacote. Por isso ha um destes
 * por canal, e o tipo leva o id do canal.
 */
public final class ForgeRawPayload implements CustomPacketPayload {
   private final CustomPacketPayload.Type<ForgeRawPayload> type;
   private final byte[] data;

   public ForgeRawPayload(CustomPacketPayload.Type<ForgeRawPayload> type, byte[] data) {
      this.type = type;
      this.data = data;
   }

   public static CustomPacketPayload.Type<ForgeRawPayload> type(ResourceLocation channel) {
      return new CustomPacketPayload.Type<>(channel);
   }

   /** Escrito a mao em vez do ajudante do CustomPacketPayload: aqui o corpo e o buffer todo, nao um formato. */
   public static StreamCodec<FriendlyByteBuf, ForgeRawPayload> codec(CustomPacketPayload.Type<ForgeRawPayload> type) {
      return new StreamCodec<FriendlyByteBuf, ForgeRawPayload>() {
         @Override
         public ForgeRawPayload decode(FriendlyByteBuf buf) {
            byte[] data = new byte[buf.readableBytes()];
            buf.readBytes(data);
            return new ForgeRawPayload(type, data);
         }

         @Override
         public void encode(FriendlyByteBuf buf, ForgeRawPayload payload) {
            buf.writeBytes(payload.data);
         }
      };
   }

   @Override
   public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
      return this.type;
   }

   /** Um buffer sobre os bytes recebidos, para o mod ler como lia o do Forge. */
   public FriendlyByteBuf buffer() {
      return new FriendlyByteBuf(Unpooled.wrappedBuffer(this.data));
   }

   public byte[] data() {
      return this.data;
   }
}
