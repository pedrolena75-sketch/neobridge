package net.neoforged.neoforge.network;

import net.minecraft.network.ConnectionProtocol;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;

/** A fase da ligacao em que uma mensagem do Forge anda. */
public class NetworkProtocol<B extends FriendlyByteBuf> {
   public static final NetworkProtocol<RegistryFriendlyByteBuf> PLAY = new NetworkProtocol<>(ConnectionProtocol.PLAY);
   public static final NetworkProtocol<FriendlyByteBuf> LOGIN = new NetworkProtocol<>(ConnectionProtocol.LOGIN);
   public static final NetworkProtocol<FriendlyByteBuf> CONFIGURATION = new NetworkProtocol<>(ConnectionProtocol.CONFIGURATION);
   private final ConnectionProtocol vanilla;

   private NetworkProtocol(ConnectionProtocol vanilla) {
      this.vanilla = vanilla;
   }

   public ConnectionProtocol toVanilla() {
      return this.vanilla;
   }

   @Override
   public String toString() {
      return "NetworkProtocol[" + this.vanilla.id() + "]";
   }
}
