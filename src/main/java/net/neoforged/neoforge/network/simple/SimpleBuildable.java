/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.network.simple;

import net.neoforged.neoforge.network.ChannelBuildable;
import net.neoforged.neoforge.network.SimpleChannel;

public interface SimpleBuildable extends ChannelBuildable<Object> {
   @Override
   SimpleChannel build();
}
