/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.common.util;

import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerLevel;

/** FakePlayer do NeoForge apoiado no FakePlayer do Fabric, para que mods dos dois lados o reconhecam. */
public class FakePlayer extends net.fabricmc.fabric.api.entity.FakePlayer {
   public FakePlayer(ServerLevel level, GameProfile name) {
      super(level, name);
   }
}
