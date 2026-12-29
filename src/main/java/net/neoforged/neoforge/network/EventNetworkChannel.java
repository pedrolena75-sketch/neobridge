/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.network;

import dev.neobridge.NeoBridge;
import dev.neobridge.network.ForgeChannel;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Consumer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.event.network.CustomPayloadEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * O canal "cru" do Forge: nao sabe nada das mensagens, entrega o buffer a quem o ouve. E este que o collective usa, e o
 * unico dos canais do Forge que se viu mesmo em uso no 1.21.1.
 */
public class EventNetworkChannel extends Channel<Object> {
   private final ForgeChannel channel;
   private final List<Consumer<CustomPayloadEvent>> listeners = new CopyOnWriteArrayList<>();

   public EventNetworkChannel(ResourceLocation id) {
      this(ChannelBuilder.named(id));
   }

   EventNetworkChannel(ChannelBuilder builder) {
      super(builder);
      this.channel = ForgeChannel.of(builder.getName());
      this.channel.setReceiver(this::receive);
   }

   public EventNetworkChannel addListener(Consumer<CustomPayloadEvent> listener) {
      if (listener != null) {
         this.listeners.add(listener);
      }

      return this;
   }

   @Override
   protected net.minecraft.network.protocol.common.custom.CustomPacketPayload neobridge$payload(Object message) {
      FriendlyByteBuf data = asBuffer(message);
      return data == null ? null : this.channel.payload(data);
   }

   private void receive(FriendlyByteBuf data, IPayloadContext context) {
      CustomPayloadEvent event = new CustomPayloadEvent(this.channel.id(), data, new CustomPayloadEvent.Context(context), 0);

      for (Consumer<CustomPayloadEvent> listener : this.listeners) {
         listener.accept(event);
      }
   }

   private static FriendlyByteBuf asBuffer(Object message) {
      if (message instanceof FriendlyByteBuf buf) {
         return buf;
      } else if (message instanceof byte[] bytes) {
         FriendlyByteBuf buf = ForgeChannel.buffer();
         buf.writeBytes(bytes);
         return buf;
      } else {
         NeoBridge.LOG
            .warn("Canal de eventos do Forge: nao sei enviar um {}, o pacote foi deitado fora", message == null ? "null" : message.getClass().getName());
         return null;
      }
   }
}
