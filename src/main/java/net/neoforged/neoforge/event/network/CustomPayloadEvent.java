/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.event.network;

import dev.neobridge.compat.VanillaStatics;
import java.util.concurrent.CompletableFuture;
import java.util.function.Supplier;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.NetworkDirection;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/** O que o Forge entrega a quem ouve um EventNetworkChannel: o buffer que chegou e de onde veio. */
public class CustomPayloadEvent extends net.neoforged.bus.api.Event {
   private final ResourceLocation channel;
   private final FriendlyByteBuf payload;
   private final CustomPayloadEvent.Context source;
   private final int loginIndex;

   public CustomPayloadEvent(ResourceLocation channel, FriendlyByteBuf payload, CustomPayloadEvent.Context source, int loginIndex) {
      this.channel = channel;
      this.payload = payload;
      this.source = source;
      this.loginIndex = loginIndex;
   }

   public ResourceLocation getChannel() {
      return this.channel;
   }

   public FriendlyByteBuf getPayload() {
      return this.payload;
   }

   public int getLoginIndex() {
      return this.loginIndex;
   }

   public CustomPayloadEvent.Context getSource() {
      return this.source;
   }

   public static class Context {
      private final IPayloadContext context;
      private final ServerPlayer sender;
      private final boolean serverSide;
      private boolean handled;

      public Context(IPayloadContext context) {
         this.context = context;
         this.serverSide = context.flow() == PacketFlow.SERVERBOUND;
         // antes de o jogador entrar (configuracao) nao ha jogador de nenhum dos lados
         Player player = context.protocol() == net.minecraft.network.ConnectionProtocol.PLAY ? context.player() : null;
         this.sender = player instanceof ServerPlayer serverPlayer ? serverPlayer : null;
      }

      /** Nulo quando o pacote chegou ao cliente: desse lado nao ha remetente. */
      public ServerPlayer getSender() {
         return this.sender;
      }

      public boolean isServerSide() {
         return this.serverSide;
      }

      public boolean isClientSide() {
         return !this.serverSide;
      }

      public NetworkDirection getDirection() {
         return this.serverSide ? NetworkDirection.PLAY_TO_SERVER : NetworkDirection.PLAY_TO_CLIENT;
      }

      public Connection getConnection() {
         // no cliente quem sabe da ligacao e o listener dele
         return this.sender != null ? VanillaStatics.connection(this.sender.connection) : this.context.connection();
      }

      public <T> io.netty.util.Attribute<T> attr(io.netty.util.AttributeKey<T> key) {
         return VanillaStatics.channel(this.getConnection()).attr(key);
      }

      public void setPacketHandled(boolean handled) {
         this.handled = handled;
      }

      public boolean getPacketHandled() {
         return this.handled;
      }

      /**
       * No Forge isto existe porque os pacotes chegam na thread da rede. Aqui ja chegam na thread do jogo, por isso o
       * trabalho corre logo — mas passa pelo contexto do NeoBridge na mesma, que sabe reencaminhar se algum dia deixar
       * de ser assim.
       */
      public CompletableFuture<Void> enqueueWork(Runnable task) {
         return this.context.enqueueWork(task);
      }

      public <T> CompletableFuture<T> enqueueWork(Supplier<T> task) {
         return this.context.enqueueWork(task);
      }

      public IPayloadContext neobridge$context() {
         return this.context;
      }
   }
}
