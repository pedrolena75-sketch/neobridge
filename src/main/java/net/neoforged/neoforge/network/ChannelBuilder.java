package net.neoforged.neoforge.network;

import net.minecraft.resources.ResourceLocation;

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

   public ChannelBuilder networkProtocolVersion(int version) {
      this.protocolVersion = version;
      return this;
   }

   public SimpleChannel simpleChannel() {
      return new SimpleChannel(this.name);
   }

   public EventNetworkChannel eventNetworkChannel() {
      return new EventNetworkChannel(this.name);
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
