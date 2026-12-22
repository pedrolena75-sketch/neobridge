package net.neoforged.neoforge.common.util;

import com.mojang.authlib.GameProfile;
import net.minecraft.server.level.ServerLevel;

/** FakePlayer do NeoForge apoiado no FakePlayer do Fabric, para que mods dos dois lados o reconhecam. */
public class FakePlayer extends net.fabricmc.fabric.api.entity.FakePlayer {
   public FakePlayer(ServerLevel level, GameProfile name) {
      super(level, name);
   }
}
