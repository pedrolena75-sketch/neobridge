package dev.neobridge.mixin.ext.client;

import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.network.Connection;
import net.neoforged.neoforge.common.extensions.IClientCommonPacketListenerExtension;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ClientCommonPacketListenerImpl.class)
public abstract class ClientCommonPacketListenerMixin implements IClientCommonPacketListenerExtension {
   @Shadow
   @Final
   protected Connection connection;

   @Override
   public Connection getConnection() {
      return this.connection;
   }
}
