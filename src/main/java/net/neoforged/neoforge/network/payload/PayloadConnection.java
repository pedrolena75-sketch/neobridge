/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.network.payload;

import io.netty.util.AttributeKey;
import java.util.function.Consumer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.neoforge.network.NetworkProtocol;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.payload.handler.PayloadHandlerProtocol;
import net.neoforged.neoforge.network.simple.handler.SimplePacket;

public interface PayloadConnection<BASE extends CustomPacketPayload> {
   <NEWBUF extends FriendlyByteBuf, NEWBASE extends CustomPacketPayload> PayloadProtocol<NEWBUF, NEWBASE> protocol(NetworkProtocol<NEWBUF> protocol);

   <NEWBUF extends FriendlyByteBuf, CTX, NEWBASE extends SimplePacket<CTX> & CustomPacketPayload> PayloadHandlerProtocol<NEWBUF, NEWBASE> protocol(AttributeKey<CTX> context, NetworkProtocol<NEWBUF> protocol);

   default <BUF extends FriendlyByteBuf> PayloadConnection<BASE> protocol(NetworkProtocol<BUF> protocol, Consumer<PayloadProtocol<BUF, BASE>> consumer) {
      consumer.accept(this.protocol(protocol));
      return this;
   }

   default <BUF extends FriendlyByteBuf, CTX, NEWBASE extends SimplePacket<CTX> & CustomPacketPayload> PayloadConnection<BASE> protocol(
      AttributeKey<CTX> context, NetworkProtocol<BUF> protocol, Consumer<PayloadHandlerProtocol<BUF, NEWBASE>> consumer
   ) {
      consumer.accept(this.protocol(context, protocol));
      return this;
   }

   default PayloadProtocol<FriendlyByteBuf, BASE> configuration() {
      return this.protocol(NetworkProtocol.CONFIGURATION);
   }

   default <CTX, NEWBASE extends SimplePacket<CTX> & CustomPacketPayload> PayloadHandlerProtocol<FriendlyByteBuf, NEWBASE> configuration(AttributeKey<CTX> context) {
      return this.protocol(context, NetworkProtocol.CONFIGURATION);
   }

   default PayloadConnection<BASE> configuration(Consumer<PayloadProtocol<FriendlyByteBuf, BASE>> consumer) {
      return this.protocol(NetworkProtocol.CONFIGURATION, consumer);
   }

   default <CTX, NEWBASE extends SimplePacket<CTX> & CustomPacketPayload> PayloadConnection<BASE> configuration(AttributeKey<CTX> context, Consumer<PayloadHandlerProtocol<FriendlyByteBuf, NEWBASE>> consumer) {
      return this.protocol(context, NetworkProtocol.CONFIGURATION, consumer);
   }

   default PayloadProtocol<FriendlyByteBuf, BASE> login() {
      return this.protocol(NetworkProtocol.LOGIN);
   }

   default <CTX, NEWBASE extends SimplePacket<CTX> & CustomPacketPayload> PayloadHandlerProtocol<FriendlyByteBuf, NEWBASE> login(AttributeKey<CTX> context) {
      return this.protocol(context, NetworkProtocol.LOGIN);
   }

   default PayloadConnection<BASE> login(Consumer<PayloadProtocol<FriendlyByteBuf, BASE>> consumer) {
      return this.protocol(NetworkProtocol.LOGIN, consumer);
   }

   default <CTX, NEWBASE extends SimplePacket<CTX> & CustomPacketPayload> PayloadConnection<BASE> login(AttributeKey<CTX> context, Consumer<PayloadHandlerProtocol<FriendlyByteBuf, NEWBASE>> consumer) {
      return this.protocol(context, NetworkProtocol.LOGIN, consumer);
   }

   default PayloadProtocol<RegistryFriendlyByteBuf, BASE> play() {
      return this.protocol(NetworkProtocol.PLAY);
   }

   default <CTX, NEWBASE extends SimplePacket<CTX> & CustomPacketPayload> PayloadHandlerProtocol<RegistryFriendlyByteBuf, NEWBASE> play(AttributeKey<CTX> context) {
      return this.protocol(context, NetworkProtocol.PLAY);
   }

   default PayloadConnection<BASE> play(Consumer<PayloadProtocol<RegistryFriendlyByteBuf, BASE>> consumer) {
      return this.protocol(NetworkProtocol.PLAY, consumer);
   }

   default <CTX, NEWBASE extends SimplePacket<CTX> & CustomPacketPayload> PayloadConnection<BASE> play(AttributeKey<CTX> context, Consumer<PayloadHandlerProtocol<RegistryFriendlyByteBuf, NEWBASE>> consumer) {
      return this.protocol(context, NetworkProtocol.PLAY, consumer);
   }

   default PayloadProtocol<FriendlyByteBuf, BASE> any() {
      return this.protocol((NetworkProtocol<FriendlyByteBuf>)null);
   }

   default <CTX, NEWBASE extends SimplePacket<CTX> & CustomPacketPayload> PayloadHandlerProtocol<FriendlyByteBuf, NEWBASE> any(AttributeKey<CTX> context) {
      return this.protocol(context, (NetworkProtocol<FriendlyByteBuf>)null);
   }

   default PayloadConnection<BASE> any(Consumer<PayloadProtocol<FriendlyByteBuf, BASE>> consumer) {
      return this.protocol((NetworkProtocol<FriendlyByteBuf>)null, consumer);
   }

   default <CTX, NEWBASE extends SimplePacket<CTX> & CustomPacketPayload> PayloadConnection<BASE> any(AttributeKey<CTX> context, Consumer<PayloadHandlerProtocol<FriendlyByteBuf, NEWBASE>> consumer) {
      return this.protocol(context, (NetworkProtocol<FriendlyByteBuf>)null, consumer);
   }
}
