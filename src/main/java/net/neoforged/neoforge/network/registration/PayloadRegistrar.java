/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.network.registration;

import dev.neobridge.network.NetworkBridge;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.neoforged.neoforge.network.handling.IPayloadHandler;

public class PayloadRegistrar {
   private final String version;
   private final HandlerThread thread;

   public PayloadRegistrar(String version) {
      this(version, HandlerThread.MAIN);
   }

   private PayloadRegistrar(String version, HandlerThread thread) {
      this.version = version;
      this.thread = thread;
   }

   /** Na fase de configuracao a Fabric API entrega os pacotes no fio da rede; na de jogo ja vem no principal. */
   private <T extends CustomPacketPayload> IPayloadHandler<T> on(IPayloadHandler<T> handler) {
      return this.thread == HandlerThread.MAIN ? new net.neoforged.neoforge.network.handling.MainThreadPayloadHandler<>(handler) : handler;
   }

   public <T extends CustomPacketPayload> PayloadRegistrar playToClient(
      Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, IPayloadHandler<T> handler
   ) {
      NetworkBridge.registerToClient(type, codec, handler);
      return this;
   }

   public <T extends CustomPacketPayload> PayloadRegistrar playToServer(
      Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, IPayloadHandler<T> handler
   ) {
      NetworkBridge.registerToServer(type, codec, handler);
      return this;
   }

   public <T extends CustomPacketPayload> PayloadRegistrar playBidirectional(
      Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> codec, IPayloadHandler<T> handler
   ) {
      NetworkBridge.registerToClient(type, codec, handler);
      NetworkBridge.registerToServer(type, codec, handler);
      return this;
   }

   public <T extends CustomPacketPayload> PayloadRegistrar configurationToClient(
      Type<T> type, StreamCodec<? super FriendlyByteBuf, T> codec, IPayloadHandler<T> handler
   ) {
      dev.neobridge.network.ConfigurationBridge.registerToClient(type, codec, this.on(handler));
      return this;
   }

   public <T extends CustomPacketPayload> PayloadRegistrar configurationToServer(
      Type<T> type, StreamCodec<? super FriendlyByteBuf, T> codec, IPayloadHandler<T> handler
   ) {
      dev.neobridge.network.ConfigurationBridge.registerToServer(type, codec, this.on(handler));
      return this;
   }

   public <T extends CustomPacketPayload> PayloadRegistrar configurationBidirectional(
      Type<T> type, StreamCodec<? super FriendlyByteBuf, T> codec, IPayloadHandler<T> handler
   ) {
      dev.neobridge.network.ConfigurationBridge.registerToClient(type, codec, this.on(handler));
      dev.neobridge.network.ConfigurationBridge.registerToServer(type, codec, this.on(handler));
      return this;
   }

   public <T extends CustomPacketPayload> PayloadRegistrar commonToClient(
      Type<T> type, StreamCodec<? super FriendlyByteBuf, T> codec, IPayloadHandler<T> handler
   ) {
      NetworkBridge.registerToClient(type, codec, handler);
      dev.neobridge.network.ConfigurationBridge.registerToClient(type, codec, this.on(handler));
      return this;
   }

   public <T extends CustomPacketPayload> PayloadRegistrar commonToServer(
      Type<T> type, StreamCodec<? super FriendlyByteBuf, T> codec, IPayloadHandler<T> handler
   ) {
      NetworkBridge.registerToServer(type, codec, handler);
      dev.neobridge.network.ConfigurationBridge.registerToServer(type, codec, this.on(handler));
      return this;
   }

   public <T extends CustomPacketPayload> PayloadRegistrar commonBidirectional(
      Type<T> type, StreamCodec<? super FriendlyByteBuf, T> codec, IPayloadHandler<T> handler
   ) {
      NetworkBridge.registerToClient(type, codec, handler);
      NetworkBridge.registerToServer(type, codec, handler);
      dev.neobridge.network.ConfigurationBridge.registerToClient(type, codec, this.on(handler));
      dev.neobridge.network.ConfigurationBridge.registerToServer(type, codec, this.on(handler));
      return this;
   }

   public PayloadRegistrar executesOn(HandlerThread thread) {
      return new PayloadRegistrar(this.version, thread);
   }

   public PayloadRegistrar versioned(String version) {
      return new PayloadRegistrar(version, this.thread);
   }

   public PayloadRegistrar optional() {
      return this;
   }

   @Override
   public String toString() {
      return "PayloadRegistrar[" + this.version + "]";
   }
}
