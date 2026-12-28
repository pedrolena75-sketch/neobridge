package net.neoforged.neoforge.network.simple;

import net.neoforged.neoforge.network.ChannelBuildable;
import net.neoforged.neoforge.network.SimpleChannel;

public interface SimpleBuildable extends ChannelBuildable<Object> {
   @Override
   SimpleChannel build();
}
