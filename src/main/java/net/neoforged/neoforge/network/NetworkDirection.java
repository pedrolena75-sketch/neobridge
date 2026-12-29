/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.network;

/** Os sentidos que o Forge distingue. Aqui so servem para responder a quem pergunta: a rede do Fabric ja sabe o seu. */
public enum NetworkDirection {
   PLAY_TO_SERVER,
   PLAY_TO_CLIENT,
   LOGIN_TO_SERVER,
   LOGIN_TO_CLIENT,
   CONFIGURATION_TO_SERVER,
   CONFIGURATION_TO_CLIENT;

   public boolean isServerbound() {
      return this == PLAY_TO_SERVER || this == LOGIN_TO_SERVER || this == CONFIGURATION_TO_SERVER;
   }

   public boolean isClientbound() {
      return !this.isServerbound();
   }

   public NetworkProtocol<?> protocol() {
      return switch (this) {
         case PLAY_TO_SERVER, PLAY_TO_CLIENT -> NetworkProtocol.PLAY;
         case LOGIN_TO_SERVER, LOGIN_TO_CLIENT -> NetworkProtocol.LOGIN;
         case CONFIGURATION_TO_SERVER, CONFIGURATION_TO_CLIENT -> NetworkProtocol.CONFIGURATION;
      };
   }

   public net.minecraft.network.protocol.PacketFlow direction() {
      return this.isServerbound() ? net.minecraft.network.protocol.PacketFlow.SERVERBOUND : net.minecraft.network.protocol.PacketFlow.CLIENTBOUND;
   }

   public <MSG> net.minecraft.network.protocol.Packet<?> buildPacket(Channel<MSG> channel, MSG message) {
      return Channel.packet(channel.neobridge$payload(message), this.isServerbound());
   }
}
