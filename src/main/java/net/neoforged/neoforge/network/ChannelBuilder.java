/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.network;

import io.netty.util.AttributeKey;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.network.Connection;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.payload.PayloadConnection;

/**
 * Como se constroi um canal no Forge. A versao de protocolo e o "opcional" sao guardados mas nao fecham ligacoes: aqui
 * o canal e sempre opcional, porque do outro lado pode estar um servidor que nao sabe o que isto e.
 */
public class ChannelBuilder {
   private final ResourceLocation name;
   private final Map<AttributeKey<?>, Function<Connection, ?>> attributes = new ConcurrentHashMap<>();
   private int protocolVersion;
   private boolean optional;

   protected ChannelBuilder(ResourceLocation name) {
      this.name = name;
   }

   public static ChannelBuilder named(ResourceLocation name) {
      return new ChannelBuilder(name);
   }

   public static ChannelBuilder named(String name) {
      return new ChannelBuilder(ResourceLocation.parse(name));
   }

   public ChannelBuilder networkProtocolVersion(int version) {
      this.protocolVersion = version;
      return this;
   }

   public ChannelBuilder optional() {
      this.optional = true;
      return this;
   }

   public ChannelBuilder optionalServer() {
      return this.optional();
   }

   public ChannelBuilder optionalClient() {
      return this.optional();
   }

   public ChannelBuilder acceptedVersions(Channel.VersionTest test) {
      return this;
   }

   public ChannelBuilder clientAcceptedVersions(Channel.VersionTest test) {
      return this;
   }

   public ChannelBuilder serverAcceptedVersions(Channel.VersionTest test) {
      return this;
   }

   public <T> ChannelBuilder attribute(AttributeKey<T> key, Supplier<T> factory) {
      return this.attribute(key, (Connection connection) -> factory.get());
   }

   public <T> ChannelBuilder attribute(AttributeKey<T> key, Function<Connection, T> factory) {
      this.attributes.put(key, factory);
      return this;
   }

   /** shortcut: so do lado do servidor, quando o jogador entra; o cliente precisa do ClientPlayConnectionEvents. */
   public ChannelBuilder connectionHandler(Consumer<Connection> handler) {
      ServerPlayConnectionEvents.INIT.register((listener, server) -> handler.accept(dev.neobridge.compat.VanillaStatics.connection(listener)));
      return this;
   }

   public SimpleChannel simpleChannel() {
      return new SimpleChannel(this);
   }

   public EventNetworkChannel eventNetworkChannel() {
      return new EventNetworkChannel(this);
   }

   public PayloadConnection<CustomPacketPayload> payloadChannel() {
      return new dev.neobridge.network.ForgePayloadChannel(this);
   }

   public ResourceLocation getName() {
      return this.name;
   }

   public int getProtocolVersion() {
      return this.protocolVersion;
   }

   public boolean isOptional() {
      return this.optional;
   }

   Map<AttributeKey<?>, Function<Connection, ?>> neobridge$attributes() {
      return this.attributes;
   }
}
