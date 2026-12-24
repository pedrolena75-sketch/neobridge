package net.neoforged.neoforge.common.extensions;

public interface IServerConfigurationPacketListenerExtension extends net.neoforged.neoforge.common.extensions.IServerCommonPacketListenerExtension {
   public abstract void finishCurrentTask(net.minecraft.server.network.ConfigurationTask.Type p0);
}
