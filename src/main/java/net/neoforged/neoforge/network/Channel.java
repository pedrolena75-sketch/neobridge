package net.neoforged.neoforge.network;

import dev.neobridge.network.NetworkBridge;
import net.minecraft.network.Connection;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.event.network.CustomPayloadEvent;

/** A base dos canais do Forge 1.21.1. O NeoForge nao a tem. */
public abstract class Channel<MSG> {
   public abstract ResourceLocation getName();

   public int getProtocolVersion() {
      return 0;
   }

   /** Se o outro lado recebe este canal. E a lista de canais do Fabric que responde. */
   public boolean isRemotePresent(Connection connection) {
      return connection != null && NetworkBridge.hasChannel(connection.getPacketListener(), this.getName());
   }

   public abstract void encode(FriendlyByteBuf buffer, MSG message);

   public abstract void send(MSG message, Connection connection);

   public abstract void send(MSG message, ForgePacketDistributor.PacketTarget target);

   public void reply(MSG message, CustomPayloadEvent.Context context) {
      this.send(message, context.getConnection());
   }

   /**
    * Que versoes do outro lado um canal aceita. O teste guarda-se e responde certo a quem o chamar, mas nao fecha
    * ligacoes: aqui um canal e sempre opcional (ver ForgeChannel).
    */
   @FunctionalInterface
   public interface VersionTest {
      VersionTest ACCEPT_MISSING = (status, version) -> status == Status.MISSING;
      VersionTest ACCEPT_VANILLA = (status, version) -> status == Status.VANILLA;

      static VersionTest exact(int version) {
         return (status, other) -> status == Status.PRESENT && other == version;
      }

      boolean accepts(Status status, int version);

      default VersionTest negate() {
         return (status, version) -> !this.accepts(status, version);
      }

      default VersionTest and(VersionTest other) {
         return (status, version) -> this.accepts(status, version) && other.accepts(status, version);
      }

      default VersionTest or(VersionTest other) {
         return (status, version) -> this.accepts(status, version) || other.accepts(status, version);
      }

      enum Status {
         VANILLA,
         MISSING,
         PRESENT
      }
   }
}
