package net.neoforged.neoforge.network.filters;

public interface DynamicChannelHandler extends io.netty.channel.ChannelHandler {
   public abstract boolean isNecessary(net.minecraft.network.Connection p0);
}
