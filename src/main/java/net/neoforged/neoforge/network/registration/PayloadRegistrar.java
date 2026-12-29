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

   public PayloadRegistrar(String version) {
      this.version = version;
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
      dev.neobridge.network.ConfigurationBridge.registerToClient(type, codec, handler);
      return this;
   }

   public <T extends CustomPacketPayload> PayloadRegistrar configurationToServer(
      Type<T> type, StreamCodec<? super FriendlyByteBuf, T> codec, IPayloadHandler<T> handler
   ) {
      dev.neobridge.network.ConfigurationBridge.registerToServer(type, codec, handler);
      return this;
   }

   public <T extends CustomPacketPayload> PayloadRegistrar configurationBidirectional(
      Type<T> type, StreamCodec<? super FriendlyByteBuf, T> codec, IPayloadHandler<T> handler
   ) {
      dev.neobridge.network.ConfigurationBridge.registerToClient(type, codec, handler);
      dev.neobridge.network.ConfigurationBridge.registerToServer(type, codec, handler);
      return this;
   }

   public <T extends CustomPacketPayload> PayloadRegistrar commonToClient(
      Type<T> type, StreamCodec<? super FriendlyByteBuf, T> codec, IPayloadHandler<T> handler
   ) {
      NetworkBridge.registerToClient(type, codec, handler);
      dev.neobridge.network.ConfigurationBridge.registerToClient(type, codec, handler);
      return this;
   }

   public <T extends CustomPacketPayload> PayloadRegistrar commonToServer(
      Type<T> type, StreamCodec<? super FriendlyByteBuf, T> codec, IPayloadHandler<T> handler
   ) {
      NetworkBridge.registerToServer(type, codec, handler);
      dev.neobridge.network.ConfigurationBridge.registerToServer(type, codec, handler);
      return this;
   }

   public <T extends CustomPacketPayload> PayloadRegistrar commonBidirectional(
      Type<T> type, StreamCodec<? super FriendlyByteBuf, T> codec, IPayloadHandler<T> handler
   ) {
      NetworkBridge.registerToClient(type, codec, handler);
      dev.neobridge.network.ConfigurationBridge.registerToClient(type, codec, handler);
      NetworkBridge.registerToServer(type, codec, handler);
      dev.neobridge.network.ConfigurationBridge.registerToServer(type, codec, handler);
      return this;
   }

   public PayloadRegistrar executesOn(HandlerThread thread) {
      return this;
   }

   public PayloadRegistrar versioned(String version) {
      return new PayloadRegistrar(version);
   }

   public PayloadRegistrar optional() {
      return this;
   }

   @Override
   public String toString() {
      return "PayloadRegistrar[" + this.version + "]";
   }
}
