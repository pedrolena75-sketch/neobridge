package net.neoforged.neoforge.network;

import dev.neobridge.network.ForgePayloadChannel;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.payload.PayloadConnection;

/**
 * Como se constroi um canal no Forge 1.21.1. A versao de protocolo e o "opcional" ficam guardados mas nao mudam nada:
 * aqui o canal e sempre opcional, porque do outro lado pode estar um servidor que nunca ouviu falar dele.
 */
public class ChannelBuilder {
   private final ResourceLocation name;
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

   public ChannelBuilder optional() {
      this.optional = true;
      return this;
   }

   public ChannelBuilder optionalServer() {
      return this;
   }

   public ChannelBuilder optionalClient() {
      return this;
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

   public ChannelBuilder networkProtocolVersion(int version) {
      this.protocolVersion = version;
      return this;
   }

   public SimpleChannel simpleChannel() {
      return new SimpleChannel(this.name, this.protocolVersion);
   }

   public EventNetworkChannel eventNetworkChannel() {
      return new EventNetworkChannel(this.name, this.protocolVersion);
   }

   /** Um canal em que cada mensagem e um CustomPacketPayload do jogo, com o seu proprio id. */
   public PayloadConnection<CustomPacketPayload> payloadChannel() {
      return new ForgePayloadChannel(this.name, this.protocolVersion).builder();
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
}
