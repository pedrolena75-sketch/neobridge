/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.network.simple;

import io.netty.util.AttributeKey;
import java.util.function.Consumer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.neoforged.neoforge.network.NetworkProtocol;
import net.neoforged.neoforge.network.simple.handler.SimpleHandlerProtocol;
import net.neoforged.neoforge.network.simple.handler.SimplePacket;

public interface SimpleConnection<BASE> {
   <NEWBUF extends FriendlyByteBuf, NEWBASE> SimpleProtocol<NEWBUF, NEWBASE> protocol(NetworkProtocol<NEWBUF> protocol);

   <NEWBUF extends FriendlyByteBuf, CTX, NEWBASE extends SimplePacket<CTX>> SimpleHandlerProtocol<NEWBUF, NEWBASE> protocol(AttributeKey<CTX> context, NetworkProtocol<NEWBUF> protocol);

   default <BUF extends FriendlyByteBuf> SimpleConnection<BASE> protocol(NetworkProtocol<BUF> protocol, Consumer<SimpleProtocol<BUF, BASE>> consumer) {
      consumer.accept(this.protocol(protocol));
      return this;
   }

   default <BUF extends FriendlyByteBuf, CTX, NEWBASE extends SimplePacket<CTX>> SimpleConnection<BASE> protocol(
      AttributeKey<CTX> context, NetworkProtocol<BUF> protocol, Consumer<SimpleHandlerProtocol<BUF, NEWBASE>> consumer
   ) {
      consumer.accept(this.protocol(context, protocol));
      return this;
   }

   default SimpleProtocol<FriendlyByteBuf, BASE> configuration() {
      return this.protocol(NetworkProtocol.CONFIGURATION);
   }

   default <CTX, NEWBASE extends SimplePacket<CTX>> SimpleHandlerProtocol<FriendlyByteBuf, NEWBASE> configuration(AttributeKey<CTX> context) {
      return this.protocol(context, NetworkProtocol.CONFIGURATION);
   }

   default SimpleConnection<BASE> configuration(Consumer<SimpleProtocol<FriendlyByteBuf, BASE>> consumer) {
      return this.protocol(NetworkProtocol.CONFIGURATION, consumer);
   }

   default <CTX, NEWBASE extends SimplePacket<CTX>> SimpleConnection<BASE> configuration(AttributeKey<CTX> context, Consumer<SimpleHandlerProtocol<FriendlyByteBuf, NEWBASE>> consumer) {
      return this.protocol(context, NetworkProtocol.CONFIGURATION, consumer);
   }

   default SimpleProtocol<FriendlyByteBuf, BASE> login() {
      return this.protocol(NetworkProtocol.LOGIN);
   }

   default <CTX, NEWBASE extends SimplePacket<CTX>> SimpleHandlerProtocol<FriendlyByteBuf, NEWBASE> login(AttributeKey<CTX> context) {
      return this.protocol(context, NetworkProtocol.LOGIN);
   }

   default SimpleConnection<BASE> login(Consumer<SimpleProtocol<FriendlyByteBuf, BASE>> consumer) {
      return this.protocol(NetworkProtocol.LOGIN, consumer);
   }

   default <CTX, NEWBASE extends SimplePacket<CTX>> SimpleConnection<BASE> login(AttributeKey<CTX> context, Consumer<SimpleHandlerProtocol<FriendlyByteBuf, NEWBASE>> consumer) {
      return this.protocol(context, NetworkProtocol.LOGIN, consumer);
   }

   default SimpleProtocol<RegistryFriendlyByteBuf, BASE> play() {
      return this.protocol(NetworkProtocol.PLAY);
   }

   default <CTX, NEWBASE extends SimplePacket<CTX>> SimpleHandlerProtocol<RegistryFriendlyByteBuf, NEWBASE> play(AttributeKey<CTX> context) {
      return this.protocol(context, NetworkProtocol.PLAY);
   }

   default SimpleConnection<BASE> play(Consumer<SimpleProtocol<RegistryFriendlyByteBuf, BASE>> consumer) {
      return this.protocol(NetworkProtocol.PLAY, consumer);
   }

   default <CTX, NEWBASE extends SimplePacket<CTX>> SimpleConnection<BASE> play(AttributeKey<CTX> context, Consumer<SimpleHandlerProtocol<RegistryFriendlyByteBuf, NEWBASE>> consumer) {
      return this.protocol(context, NetworkProtocol.PLAY, consumer);
   }

   default SimpleProtocol<FriendlyByteBuf, BASE> any() {
      return this.protocol((NetworkProtocol<FriendlyByteBuf>)null);
   }

   default <CTX, NEWBASE extends SimplePacket<CTX>> SimpleHandlerProtocol<FriendlyByteBuf, NEWBASE> any(AttributeKey<CTX> context) {
      return this.protocol(context, (NetworkProtocol<FriendlyByteBuf>)null);
   }

   default SimpleConnection<BASE> any(Consumer<SimpleProtocol<FriendlyByteBuf, BASE>> consumer) {
      return this.protocol((NetworkProtocol<FriendlyByteBuf>)null, consumer);
   }

   default <CTX, NEWBASE extends SimplePacket<CTX>> SimpleConnection<BASE> any(AttributeKey<CTX> context, Consumer<SimpleHandlerProtocol<FriendlyByteBuf, NEWBASE>> consumer) {
      return this.protocol(context, (NetworkProtocol<FriendlyByteBuf>)null, consumer);
   }
}
