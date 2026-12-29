package net.neoforged.neoforge.network.registration;

public class NetworkRegistry {
   public static final java.util.List<java.lang.Integer> SUPPORTED_COMMON_NETWORKING_VERSIONS = null;
   private static final org.slf4j.Logger LOGGER = null;
   private static final java.util.Map<net.minecraft.resources.ResourceLocation, net.minecraft.network.codec.StreamCodec<net.minecraft.network.FriendlyByteBuf, ? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload>> BUILTIN_PAYLOADS = null;
   private static final java.util.Map<net.minecraft.network.ConnectionProtocol, java.util.Map<net.minecraft.resources.ResourceLocation, net.neoforged.neoforge.network.registration.PayloadRegistration<?>>> PAYLOAD_REGISTRATIONS = null;
   private static boolean setup;
   private NetworkRegistry() {
   }
   public static void setup() {
   }
   public static <T extends net.minecraft.network.protocol.common.custom.CustomPacketPayload, B extends net.minecraft.network.FriendlyByteBuf> void register(net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type<T> p0, net.minecraft.network.codec.StreamCodec<? super B, T> p1, net.neoforged.neoforge.network.handling.IPayloadHandler<T> p2, java.util.List<net.minecraft.network.ConnectionProtocol> p3, java.util.Optional<net.minecraft.network.protocol.PacketFlow> p4, java.lang.String p5, boolean p6) {
   }
   public static net.minecraft.network.codec.StreamCodec<? super net.minecraft.network.FriendlyByteBuf, ? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload> getCodec(net.minecraft.resources.ResourceLocation p0, net.minecraft.network.ConnectionProtocol p1, net.minecraft.network.protocol.PacketFlow p2) {
      return (net.minecraft.network.codec.StreamCodec<? super net.minecraft.network.FriendlyByteBuf, ? extends net.minecraft.network.protocol.common.custom.CustomPacketPayload>)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.codec.StreamCodec.class, null, NetworkRegistry.class, "net/neoforged/neoforge/network/registration/NetworkRegistry", "getCodec");
   }
   public static boolean isModdedPayload(net.minecraft.network.protocol.common.custom.CustomPacketPayload p0) {
      return false;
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
      return dev.neobridge.network.NetworkBridge.hasChannel(p0, p1);
   }
   public static boolean hasChannel(net.minecraft.network.Connection p0, net.minecraft.network.ConnectionProtocol p1, net.minecraft.resources.ResourceLocation p2) {
      return dev.neobridge.network.NetworkBridge.hasChannel(p0.getPacketListener(), p2);
   }
   public static <T extends net.minecraft.network.PacketListener> java.util.List<net.minecraft.network.protocol.Packet<?>> filterGameBundlePackets(io.netty.channel.ChannelHandlerContext p0, java.lang.Iterable<net.minecraft.network.protocol.Packet<? super T>> p1) {
      return (java.util.List<net.minecraft.network.protocol.Packet<?>>)dev.neobridge.runtime.LateLink.stub(java.util.List.class, null, NetworkRegistry.class, "net/neoforged/neoforge/network/registration/NetworkRegistry", "filterGameBundlePackets");
   }
   public static void configureMockConnection(net.minecraft.network.Connection p0) {
   }
   public static void onMinecraftRegister(net.minecraft.network.Connection p0, java.util.Set<net.minecraft.resources.ResourceLocation> p1) {
   }
   public static void onMinecraftUnregister(net.minecraft.network.Connection p0, java.util.Set<net.minecraft.resources.ResourceLocation> p1) {
   }
   public static java.util.Set<net.minecraft.resources.ResourceLocation> getInitialListeningChannels(net.minecraft.network.protocol.PacketFlow p0) {
      return (java.util.Set<net.minecraft.resources.ResourceLocation>)dev.neobridge.runtime.LateLink.stub(java.util.Set.class, null, NetworkRegistry.class, "net/neoforged/neoforge/network/registration/NetworkRegistry", "getInitialListeningChannels");
   }
   public static java.util.Set<net.minecraft.resources.ResourceLocation> getInitialServerUnregisterChannels() {
      return (java.util.Set<net.minecraft.resources.ResourceLocation>)dev.neobridge.runtime.LateLink.stub(java.util.Set.class, null, NetworkRegistry.class, "net/neoforged/neoforge/network/registration/NetworkRegistry", "getInitialServerUnregisterChannels");
   }
   public static void checkCommonVersion(net.neoforged.neoforge.common.extensions.ICommonPacketListener p0, net.neoforged.neoforge.network.payload.CommonVersionPayload p1) {
   }
   public static void onCommonRegister(net.neoforged.neoforge.common.extensions.ICommonPacketListener p0, net.neoforged.neoforge.network.payload.CommonRegisterPayload p1) {
   }
   public static java.util.Set<net.minecraft.resources.ResourceLocation> getCommonPlayChannels(net.minecraft.network.protocol.PacketFlow p0) {
      return (java.util.Set<net.minecraft.resources.ResourceLocation>)dev.neobridge.runtime.LateLink.stub(java.util.Set.class, null, NetworkRegistry.class, "net/neoforged/neoforge/network/registration/NetworkRegistry", "getCommonPlayChannels");
   }
   public static void onConfigurationFinished(net.neoforged.neoforge.common.extensions.ICommonPacketListener p0) {
   }
   public static net.neoforged.neoforge.network.connection.ConnectionType getConnectionType(net.minecraft.network.Connection p0) {
      return p0.getPacketListener() instanceof net.neoforged.neoforge.common.extensions.ICommonPacketListener listener ? listener.getConnectionType() : net.neoforged.neoforge.network.connection.ConnectionType.OTHER;
   }
   public static <T> java.util.concurrent.CompletableFuture<T> guard(java.util.concurrent.CompletableFuture<T> p0, net.minecraft.resources.ResourceLocation p1) {
      return (java.util.concurrent.CompletableFuture<T>)dev.neobridge.runtime.LateLink.stub(java.util.concurrent.CompletableFuture.class, null, NetworkRegistry.class, "net/neoforged/neoforge/network/registration/NetworkRegistry", "guard");
   }
   public static <T extends net.minecraft.network.PacketListener> void handlePacketUnchecked(net.minecraft.network.protocol.Packet<T> p0, net.minecraft.network.PacketListener p1) {
   }
   private static void dumpStackToLog() {
   }
}
