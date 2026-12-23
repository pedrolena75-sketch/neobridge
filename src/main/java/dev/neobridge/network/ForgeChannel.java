package dev.neobridge.network;

import dev.neobridge.NeoBridge;
import io.netty.buffer.Unpooled;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * Um canal do Forge por cima da rede do Fabric. O Forge da ao mod um canal com um id e deixa-o mandar o que quiser la
 * dentro; o Fabric quer um tipo de pacote registado. Esta classe faz a ponte: um tipo por canal, registado nos dois
 * sentidos assim que o canal nasce, e a entrega dos bytes a quem o canal mandar.
 *
 * <p>Nao ha aqui negociacao de versao de protocolo. O Forge recusa a ligacao quando as versoes nao batem certo; aqui o
 * canal existe sempre, que e o comportamento de um canal <em>opcional</em> do Forge e o unico que faz sentido quando do
 * outro lado pode estar um servidor que nem sabe o que isto e.
 */
public final class ForgeChannel {
   private static final Map<ResourceLocation, ForgeChannel> CHANNELS = new ConcurrentHashMap<>();

   private final ResourceLocation id;
   private final CustomPacketPayload.Type<ForgeRawPayload> type;
   private volatile ForgeChannel.Receiver receiver;

   private ForgeChannel(ResourceLocation id) {
      this.id = id;
      this.type = ForgeRawPayload.type(id);
      StreamCodec<FriendlyByteBuf, ForgeRawPayload> codec = ForgeRawPayload.codec(this.type);
      NetworkBridge.registerToClient(this.type, codec, this::deliver);
      NetworkBridge.registerToServer(this.type, codec, this::deliver);
   }

   /** O canal com este id, criado a primeira vez que alguem o pede. */
   public static ForgeChannel of(ResourceLocation id) {
      return CHANNELS.computeIfAbsent(id, ForgeChannel::new);
   }

   public void setReceiver(ForgeChannel.Receiver receiver) {
      this.receiver = receiver;
   }

   /** Um mod que rebente a tratar um pacote nao pode levar o jogo com ele. */
   private void deliver(ForgeRawPayload payload, IPayloadContext context) {
      ForgeChannel.Receiver target = this.receiver;
      if (target != null) {
         try {
            target.receive(payload.buffer(), context);
         } catch (Throwable e) {
            NeoBridge.LOG.error("O canal {} do Forge rebentou a tratar um pacote", this.id, e);
         }
      }
   }

   public void sendToPlayer(ServerPlayer player, FriendlyByteBuf data) {
      NetworkBridge.sendToPlayer(player, this.payload(data));
   }

   public void sendToServer(FriendlyByteBuf data) {
      NetworkBridge.sendToServer(this.payload(data));
   }

   public ForgeRawPayload payload(FriendlyByteBuf data) {
      return new ForgeRawPayload(this.type, bytes(data));
   }

   public ResourceLocation id() {
      return this.id;
   }

   /** Le sem gastar o buffer: o mod pode ter guardado o seu e querer manda-lo a mais do que um jogador. */
   private static byte[] bytes(FriendlyByteBuf buf) {
      byte[] out = new byte[buf.readableBytes()];
      buf.getBytes(buf.readerIndex(), out);
      return out;
   }

   /**
    * Um buffer para o mod escrever. RegistryFriendlyByteBuf sempre que haja mundo: em 1.21.1 e o unico que escreve um
    * ItemStack, e os mods do Forge contam com ele (chegam a faze-lhe o cast).
    */
   public static FriendlyByteBuf buffer() {
      net.minecraft.core.RegistryAccess registries = NetworkBridge.registries();
      io.netty.buffer.ByteBuf raw = Unpooled.buffer();
      return registries == null ? new FriendlyByteBuf(raw) : new net.minecraft.network.RegistryFriendlyByteBuf(raw, registries);
   }

   /**
    * Entrega ao jogador, ou ao servidor quando quem envia esta do lado do cliente. Sem jogador e sem ser do lado do
    * cliente nao ha para onde mandar: deita-se fora com um aviso, porque cair ai no sendToServer rebentava o tick de um
    * servidor dedicado com IllegalStateException.
    *
    * <p>O {@code clientSide} tem de vir de quem chama (do sentido da ligacao, ou do contexto da mensagem), e nao de
    * haver servidor: num mundo de um jogador ha servidor integrado e o cliente esta ca na mesma, e por essa conta os
    * pacotes do cliente para o servidor eram todos deitados fora.
    */
   public void sendTo(ServerPlayer player, boolean clientSide, FriendlyByteBuf data) {
      if (player != null) {
         this.sendToPlayer(player, data);
      } else if (clientSide || NetworkBridge.hasClient()) {
         // Sem jogador e num cliente fisico so ha um destino possivel. O idioma do Forge num handler do cliente e
         // sendTo(msg, ctx.getNetworkManager(), PLAY_TO_SERVER), e esse getNetworkManager devolve null sempre que nao
         // ha sender, ou seja sempre no cliente: por isso nao se pode decidir so pela ligacao.
         this.sendToServer(data);
      } else {
         NeoBridge.LOG.warn("Canal {} do Forge: nao ha jogador para esta ligacao, o pacote foi deitado fora", this.id);
      }
   }

   @FunctionalInterface
   public interface Receiver {
      void receive(FriendlyByteBuf data, IPayloadContext context);
   }
}
