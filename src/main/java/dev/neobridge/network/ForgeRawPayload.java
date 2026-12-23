package dev.neobridge.network;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;
import net.minecraft.core.RegistryAccess;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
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
   /** Os registos que vieram com o pacote recebido (null no envio): sem eles o mod nao consegue ler um ItemStack. */
   private final RegistryAccess registries;

   public ForgeRawPayload(CustomPacketPayload.Type<ForgeRawPayload> type, byte[] data) {
      this(type, data, null);
   }

   public ForgeRawPayload(CustomPacketPayload.Type<ForgeRawPayload> type, byte[] data, RegistryAccess registries) {
      this.type = type;
      this.data = data;
      this.registries = registries;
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
            // nos canais de play o Fabric entrega um RegistryFriendlyByteBuf: guardam-se os registos para o buffer abaixo
            return new ForgeRawPayload(type, data, buf instanceof RegistryFriendlyByteBuf registry ? registry.registryAccess() : null);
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
      ByteBuf raw = Unpooled.wrappedBuffer(this.data);
      return this.registries == null ? new FriendlyByteBuf(raw) : new RegistryFriendlyByteBuf(raw, this.registries);
   }

   public byte[] data() {
      return this.data;
   }
}
