/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.client;

import java.util.Collection;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.client.Minecraft;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;

public class ClientCommandSourceStack extends CommandSourceStack {
   public ClientCommandSourceStack(CommandSource source, Vec3 position, Vec2 rotation, int permission, String plainTextName, Component displayName, Entity executing) {
      super(source, position, rotation, null, permission, plainTextName, displayName, null, executing);
   }

   @Override
   public Collection<String> getOnlinePlayerNames() {
      return Minecraft.getInstance().getConnection().getOnlinePlayers().stream().map(e -> e.getProfile().getName()).collect(Collectors.toList());
   }

   @Override
   public Set<ResourceKey<Level>> levels() {
      return Minecraft.getInstance().getConnection().levels();
   }

   public Level getUnsidedLevel() {
      return Minecraft.getInstance().level;
   }
}
