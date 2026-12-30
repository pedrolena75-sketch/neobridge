/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.network;

import dev.neobridge.NeoBridge;
import dev.neobridge.compat.VanillaStatics;
import dev.neobridge.network.NetworkBridge;
import io.netty.util.AttributeKey;
import java.util.Map;
import java.util.function.Function;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.network.CustomPayloadEvent;

/** O que todos os canais do Forge tem em comum: a quem chega cada mensagem. O que vai la dentro e com cada canal. */
public abstract class Channel<MSG> {
   protected final ResourceLocation name;
   private final int protocolVersion;
   private final Map<AttributeKey<?>, Function<Connection, ?>> attributes;

   protected Channel(ChannelBuilder builder) {
      this.name = builder.getName();
      this.protocolVersion = builder.getProtocolVersion();
      this.attributes = builder.neobridge$attributes();
   }

   /** A mensagem pronta a sair, ou null se nao for deste canal. */
   protected abstract CustomPacketPayload neobridge$payload(MSG message);

   public ResourceLocation getName() {
      return this.name;
   }

   public int getProtocolVersion() {
      return this.protocolVersion;
   }

   /**
    * Se o outro lado anunciou este canal. Sem ligacao responde-se que sim: num handler do cliente o getNetworkManager
    * do Forge chega aqui nulo, e o pacote segue na mesma.
    */
   public boolean isRemotePresent(Connection connection) {
      return connection == null || NetworkBridge.hasChannel(connection, this.name);
   }

   /** Ainda na fase de configuracao nao ha jogador: a mensagem vai direta pela ligacao. */
   private boolean neobridge$sendConfiguring(MSG message, Connection connection) {
      if (connection == null || connection.getPacketListener() == null
         || connection.getPacketListener().protocol() != net.minecraft.network.ConnectionProtocol.CONFIGURATION) {
         return false;
      }

      boolean clientSide = ForgePacketDistributor.isClientSide(connection);
      CustomPacketPayload payload = clientSide || NetworkBridge.hasChannel(connection, this.name) ? this.neobridge$payload(message) : null;
      if (payload != null) {
         connection.send(packet(payload, clientSide));
      }

      return true;
   }

   public void send(MSG message, Connection connection) {
      if (this.neobridge$sendConfiguring(message, connection)) {
         return;
      }

      this.neobridge$sendTo(message, ForgePacketDistributor.playerFor(connection), ForgePacketDistributor.isClientSide(connection));
   }

   public void send(MSG message, ForgePacketDistributor.PacketTarget target) {
      CustomPacketPayload payload = target == null ? null : this.neobridge$payload(message);
      if (payload == null) {
         return;
      }

      if (target.custom()) {
         target.send(packet(payload, target.toServer()));
      } else if (target.toServer()) {
         NetworkBridge.sendToServer(payload);
      } else {
         for (ServerPlayer player : target.players()) {
            NetworkBridge.sendToPlayer(player, payload);
         }
      }
   }

   public void reply(MSG message, CustomPayloadEvent.Context context) {
      if (context != null && this.neobridge$sendConfiguring(message, context.getConnection())) {
         return;
      }

      this.neobridge$sendTo(message, context == null ? null : context.getSender(), context != null && context.isClientSide());
   }

   protected final void neobridge$sendTo(MSG message, ServerPlayer player, boolean clientSide) {
      CustomPacketPayload payload = this.neobridge$payload(message);
      if (payload == null) {
         return;
      }

      if (player != null) {
         NetworkBridge.sendToPlayer(player, payload);
      } else if (clientSide || NetworkBridge.hasClient()) {
         // Sem jogador e num cliente fisico so ha um destino possivel. O idioma do Forge num handler do cliente e
         // sendTo(msg, ctx.getNetworkManager(), PLAY_TO_SERVER), e esse getNetworkManager devolve null sempre que nao
         // ha sender, ou seja sempre no cliente: por isso nao se pode decidir so pela ligacao.
         NetworkBridge.sendToServer(payload);
      } else {
         NeoBridge.LOG.warn("Canal {} do Forge: nao ha jogador para esta ligacao, o pacote foi deitado fora", this.name);
      }
   }

   static Packet<?> packet(CustomPacketPayload payload, boolean toServer) {
      return toServer ? new ServerboundCustomPayloadPacket(payload) : new ClientboundCustomPayloadPacket(payload);
   }

   /**
    * O contexto que o mod pendurou na ligacao com o ChannelBuilder.attribute.
    * shortcut: so nasce quando chega a primeira mensagem que o pede; passar para o inicio da ligacao se um mod o ler antes.
    */
   @SuppressWarnings("unchecked")
   protected final <C> C neobridge$attribute(AttributeKey<C> key, CustomPayloadEvent.Context context) {
      Connection connection = context.getConnection();
      if (connection == null) {
         return null;
      }

      io.netty.util.Attribute<C> attribute = VanillaStatics.channel(connection).attr(key);
      Function<Connection, ?> factory = this.attributes.get(key);
      if (attribute.get() == null && factory != null) {
         attribute.compareAndSet(null, (C)factory.apply(connection));
      }

      return attribute.get();
   }

   /** Que versoes do outro lado o mod aceita. Aqui o canal e sempre opcional, por isso a resposta nao fecha a ligacao. */
   @FunctionalInterface
   public interface VersionTest {
      Channel.VersionTest ACCEPT_MISSING = (status, version) -> status == Channel.VersionTest.Status.MISSING;
      Channel.VersionTest ACCEPT_VANILLA = (status, version) -> status == Channel.VersionTest.Status.VANILLA;

      static Channel.VersionTest exact(int version) {
         return (status, remote) -> status == Channel.VersionTest.Status.PRESENT && version == remote;
      }

      boolean accepts(Channel.VersionTest.Status status, int version);

      default Channel.VersionTest negate() {
         return (status, version) -> !this.accepts(status, version);
      }

      default Channel.VersionTest and(Channel.VersionTest other) {
         return (status, version) -> this.accepts(status, version) && other.accepts(status, version);
      }

      default Channel.VersionTest or(Channel.VersionTest other) {
         return (status, version) -> this.accepts(status, version) || other.accepts(status, version);
      }

      enum Status {
         MISSING,
         VANILLA,
         PRESENT
      }
   }
}
