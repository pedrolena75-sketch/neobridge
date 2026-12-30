package net.neoforged.neoforge.network.payload;

import java.util.function.Consumer;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.neoforge.network.NetworkProtocol;

/** O passo em que o mod diz a fase da ligacao. A fase nula quer dizer qualquer uma. */
public interface PayloadConnection<BASE extends CustomPacketPayload> {
   <BUF extends FriendlyByteBuf> PayloadProtocol<BUF, BASE> protocol(NetworkProtocol<BUF> protocol);

   default <BUF extends FriendlyByteBuf> PayloadConnection<BASE> protocol(NetworkProtocol<BUF> protocol, Consumer<PayloadProtocol<BUF, BASE>> consumer) {
      consumer.accept(this.protocol(protocol));
      return this;
   }

   default PayloadProtocol<FriendlyByteBuf, BASE> configuration() {
      return this.protocol(NetworkProtocol.CONFIGURATION);
   }

   default PayloadConnection<BASE> configuration(Consumer<PayloadProtocol<FriendlyByteBuf, BASE>> consumer) {
      return this.protocol(NetworkProtocol.CONFIGURATION, consumer);
   }

   default PayloadProtocol<FriendlyByteBuf, BASE> login() {
      return this.protocol(NetworkProtocol.LOGIN);
   }

   default PayloadConnection<BASE> login(Consumer<PayloadProtocol<FriendlyByteBuf, BASE>> consumer) {
      return this.protocol(NetworkProtocol.LOGIN, consumer);
   }

   default PayloadProtocol<RegistryFriendlyByteBuf, BASE> play() {
      return this.protocol(NetworkProtocol.PLAY);
   }

   default PayloadConnection<BASE> play(Consumer<PayloadProtocol<RegistryFriendlyByteBuf, BASE>> consumer) {
      return this.protocol(NetworkProtocol.PLAY, consumer);
   }

   default PayloadProtocol<FriendlyByteBuf, BASE> any() {
      return this.protocol((NetworkProtocol<FriendlyByteBuf>)null);
   }

   default PayloadConnection<BASE> any(Consumer<PayloadProtocol<FriendlyByteBuf, BASE>> consumer) {
      return this.protocol((NetworkProtocol<FriendlyByteBuf>)null, consumer);
   }
}
