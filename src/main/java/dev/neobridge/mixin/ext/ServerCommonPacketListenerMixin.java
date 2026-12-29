package dev.neobridge.mixin.ext;

import net.minecraft.network.Connection;
import net.minecraft.server.network.ServerCommonPacketListenerImpl;
import net.neoforged.neoforge.common.extensions.IServerCommonPacketListenerExtension;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

@Mixin(ServerCommonPacketListenerImpl.class)
public abstract class ServerCommonPacketListenerMixin implements IServerCommonPacketListenerExtension {
   @Shadow
   @Final
   public Connection connection;

   @Override
   public Connection getConnection() {
      return this.connection;
   }
}
