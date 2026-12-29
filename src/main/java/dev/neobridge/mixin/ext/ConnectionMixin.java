package dev.neobridge.mixin.ext;

import dev.neobridge.ext.ConnectionAccess;
import io.netty.channel.Channel;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketListener;
import net.minecraft.network.ProtocolInfo;
import net.minecraft.network.protocol.PacketFlow;
import net.minecraft.network.protocol.handshake.ServerHandshakePacketListener;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Connection.class)
public abstract class ConnectionMixin implements ConnectionAccess {
   @Shadow
   @Final
   private static ProtocolInfo<ServerHandshakePacketListener> INITIAL_PROTOCOL;
   @Shadow
   private Channel channel;
   @Shadow
   @Final
   private PacketFlow receiving;
   @Unique
   private ProtocolInfo<?> neobridge$inbound = INITIAL_PROTOCOL;

   @Inject(method = "setupInboundProtocol", at = @At("RETURN"))
   private void neobridge$protocol(ProtocolInfo<?> protocol, PacketListener listener, CallbackInfo ci) {
      this.neobridge$inbound = protocol;
   }

   @Override
   public Channel channel() {
      return this.channel;
   }

   @Override
   public PacketFlow getDirection() {
      return this.receiving;
   }

   @Override
   public ProtocolInfo<?> getInboundProtocol() {
      return this.neobridge$inbound;
   }
}
