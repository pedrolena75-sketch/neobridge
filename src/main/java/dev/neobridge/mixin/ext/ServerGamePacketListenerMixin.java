package dev.neobridge.mixin.ext;

import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.neoforged.neoforge.common.extensions.IServerGamePacketListenerExtension;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(ServerGamePacketListenerImpl.class)
public abstract class ServerGamePacketListenerMixin implements IServerGamePacketListenerExtension {
}
