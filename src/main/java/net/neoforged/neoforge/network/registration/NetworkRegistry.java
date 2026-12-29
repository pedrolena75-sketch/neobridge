/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.network.registration;

public class NetworkRegistry {
   public static final java.util.List<java.lang.Integer> SUPPORTED_COMMON_NETWORKING_VERSIONS = java.util.List.of(1);
   private static final org.slf4j.Logger LOGGER = com.mojang.logging.LogUtils.getLogger();
   /** Os codecs que os mods registaram, por fase da ligacao, sentido e pacote. */
   private static final java.util.Map<String, net.minecraft.network.codec.StreamCodec<?, ?>> CODECS = new java.util.concurrent.ConcurrentHashMap<>();
   private static boolean setup;
   private NetworkRegistry() {
   }
   public static void setup() {
   }
   public static <T extends net.minecraft.network.protocol.common.custom.CustomPacketPayload, B extends net.minecraft.network.FriendlyByteBuf> void register(net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<T> p0, net.minecraft.network.codec.StreamCodec<? super B, T> p1, net.neoforged.neoforge.network.handling.IPayloadHandler<T> p2, java.util.List<net.minecraft.network.ConnectionProtocol> p3, java.util.Optional<net.minecraft.network.protocol.PacketFlow> p4, java.lang.String p5, boolean p6) {
   }
   private static String key(net.minecraft.network.ConnectionProtocol protocol, net.minecraft.network.protocol.PacketFlow flow, net.minecraft.resources.ResourceLocation id) {
      return protocol + "/" + flow + "/" + id;
   }

   /** Guarda o codec e devolve o que se deve usar mesmo: ha mods (owo) que trocam o resultado do getCodec por mixin. */
   @SuppressWarnings("unchecked")
   public static <B, T> net.minecraft.network.codec.StreamCodec<B, T> neobridge$register(
      net.minecraft.network.ConnectionProtocol protocol, net.minecraft.network.protocol.PacketFlow flow, net.minecraft.resources.ResourceLocation id, net.minecraft.network.codec.StreamCodec<B, T> codec
   ) {
      CODECS.put(key(protocol, flow, id), codec);
      return (net.minecraft.network.codec.StreamCodec<B, T>)(Object)getCodec(id, protocol, flow);
   }

   // a ordem dos return conta: o mixin do owo agarra-se ao quarto, o do codec registado (no NeoForge o primeiro e o dos pacotes dele)
   @SuppressWarnings("unchecked")
   public static net.minecraft.network.codec.StreamCodec<? super net.minecraft.network.FriendlyByteBuf, ? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> getCodec(net.minecraft.resources.ResourceLocation id, net.minecraft.network.ConnectionProtocol protocol, net.minecraft.network.protocol.PacketFlow flow) {
      if (id == null) {
         return null;
      }

      if (protocol != net.minecraft.network.ConnectionProtocol.PLAY && protocol != net.minecraft.network.ConnectionProtocol.CONFIGURATION) {
         LOGGER.error("Pacote {} pedido fora das fases de configuracao e de jogo", id);
         return null;
      }

      net.minecraft.network.codec.StreamCodec<?, ?> codec = CODECS.get(key(protocol, flow, id));
      if (codec == null) {
         LOGGER.warn("No registration for payload {}; refusing to decode.", id);
         return null;
      }

      return (net.minecraft.network.codec.StreamCodec<? super net.minecraft.network.FriendlyByteBuf, ? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload>)codec;
   }
   public static boolean isModdedPayload(net.minecraft.network.protocol.common.custom.CustomPacketPayload p0) {
      return !(p0 instanceof net.minecraft.network.protocol.common.custom.DiscardedPayload) && !"minecraft".equals(p0.type().id().getNamespace());
   }
   public static void handleModdedPayload(net.minecraft.network.protocol.common.ServerCommonPacketListener p0, net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket p1) {
   }
   public static void handleModdedPayload(net.minecraft.network.protocol.common.ClientCommonPacketListener p0, net.minecraft.network.protocol.common.ClientboundCustomPayloadPacket p1) {
   }
   public static void initializeNeoForgeConnection(net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener p0, java.util.Map<net.minecraft.network.ConnectionProtocol, java.util.Set<net.neoforged.neoforge.network.payload.ModdedNetworkQueryComponent>> p1) {
   }
   public static boolean initializeOtherConnection(net.minecraft.network.protocol.configuration.ServerConfigurationPacketListener p0) {
      return false;
   }
   public static void checkPacket(net.minecraft.network.protocol.Packet<?> p0, net.minecraft.network.protocol.common.ServerCommonPacketListener p1) {
   }
   public static void checkPacket(net.minecraft.network.protocol.Packet<?> p0, net.minecraft.network.protocol.common.ClientCommonPacketListener p1) {
   }
   private static boolean hasAdhocChannel(net.minecraft.network.ConnectionProtocol p0, net.minecraft.resources.ResourceLocation p1, net.minecraft.network.protocol.PacketFlow p2) {
      return false;
   }
   public static void onNetworkQuery(net.minecraft.network.protocol.configuration.ClientConfigurationPacketListener p0) {
   }
   public static void initializeNeoForgeConnection(net.minecraft.network.protocol.configuration.ClientConfigurationPacketListener p0, net.neoforged.neoforge.network.registration.NetworkPayloadSetup p1) {
   }
   public static void initializeOtherConnection(net.minecraft.network.protocol.configuration.ClientConfigurationPacketListener p0) {
   }
   public static boolean hasChannel(net.neoforged.neoforge.common.extensions.ICommonPacketListener p0, net.minecraft.resources.ResourceLocation p1) {
      return hasChannel(p0.getConnection(), p0.protocol(), p1);
   }
   public static boolean hasChannel(net.minecraft.network.Connection p0, net.minecraft.network.ConnectionProtocol p1, net.minecraft.resources.ResourceLocation p2) {
      return dev.neobridge.network.NetworkBridge.hasChannel(p0, p2);
   }
   public static <T extends net.minecraft.network.PacketListener> java.util.List<net.minecraft.network.protocol.Packet<?>> filterGameBundlePackets(io.netty.channel.ChannelHandlerContext p0, java.lang.Iterable<net.minecraft.network.protocol.Packet<? super T>> p1) {
      return com.google.common.collect.Lists.newArrayList(p1);
   }
   public static void configureMockConnection(net.minecraft.network.Connection p0) {
   }
   public static void onMinecraftRegister(net.minecraft.network.Connection p0, java.util.Set<net.minecraft.resources.ResourceLocation> p1) {
   }
   public static void onMinecraftUnregister(net.minecraft.network.Connection p0, java.util.Set<net.minecraft.resources.ResourceLocation> p1) {
   }
   public static java.util.Set<net.minecraft.resources.ResourceLocation> getInitialListeningChannels(net.minecraft.network.protocol.PacketFlow p0) {
      return java.util.Set.of();
   }
   public static java.util.Set<net.minecraft.resources.ResourceLocation> getInitialServerUnregisterChannels() {
      return java.util.Set.of();
   }
   public static void checkCommonVersion(net.neoforged.neoforge.common.extensions.ICommonPacketListener p0, net.neoforged.neoforge.network.payload.CommonVersionPayload p1) {
   }
   public static void onCommonRegister(net.neoforged.neoforge.common.extensions.ICommonPacketListener p0, net.neoforged.neoforge.network.payload.CommonRegisterPayload p1) {
   }
   public static java.util.Set<net.minecraft.resources.ResourceLocation> getCommonPlayChannels(net.minecraft.network.protocol.PacketFlow p0) {
      return java.util.Set.of();
   }
   public static void onConfigurationFinished(net.neoforged.neoforge.common.extensions.ICommonPacketListener p0) {
   }
   public static net.neoforged.neoforge.network.connection.ConnectionType getConnectionType(net.minecraft.network.Connection p0) {
      return net.neoforged.neoforge.network.connection.ConnectionType.NEOFORGE;
   }
   public static <T> java.util.concurrent.CompletableFuture<T> guard(java.util.concurrent.CompletableFuture<T> p0, net.minecraft.resources.ResourceLocation p1) {
      return p0.exceptionally(ex -> {
         LOGGER.error("Failed to process a synchronized task of the payload: {}", p1, ex);
         return null;
      });
   }
   @SuppressWarnings("unchecked")
   public static <T extends net.minecraft.network.PacketListener> void handlePacketUnchecked(net.minecraft.network.protocol.Packet<T> p0, net.minecraft.network.PacketListener p1) {
      p0.handle((T)p1);
   }
   private static void dumpStackToLog() {
   }
}
