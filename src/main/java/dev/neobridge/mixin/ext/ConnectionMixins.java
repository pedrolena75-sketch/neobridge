package dev.neobridge.mixin.ext;

import io.netty.channel.Channel;
import java.util.Objects;
import net.minecraft.network.Connection;
import net.minecraft.network.PacketListener;
import net.minecraft.network.ProtocolInfo;
import net.minecraft.network.protocol.PacketFlow;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** O que o NeoForge acrescenta a Connection e que os mods de rede usam (ex.: a direcao de um pacote). */
public final class ConnectionMixins {
   private ConnectionMixins() {
   }
   @Mixin(Connection.class)
   public abstract static class Members {
      @Shadow
      private Channel channel;
      @Shadow
      @Final
      private PacketFlow receiving;
      @Unique
      private ProtocolInfo<?> neobridge$inbound;

      @Inject(method = "setupInboundProtocol", at = @At("HEAD"))
      private void neobridge$inbound(ProtocolInfo<?> protocol, PacketListener listener, CallbackInfo ci) {
         this.neobridge$inbound = protocol;
      }

      public Channel channel() {
         return this.channel;
      }

      public PacketFlow getDirection() {
         return this.receiving;
      }

      public ProtocolInfo<?> getInboundProtocol() {
         return Objects.requireNonNull(this.neobridge$inbound, "Inbound protocol not set?");
      }
   }
}
