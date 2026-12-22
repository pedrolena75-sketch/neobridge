package net.neoforged.neoforge.common;

import com.mojang.authlib.GameProfile;
import dev.neobridge.network.NetworkBridge;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

public final class UsernameCache {
   private UsernameCache() {
   }

   public static String getLastKnownUsername(UUID uuid) {
      MinecraftServer server = NetworkBridge.server();
      if (server == null) {
         return null;
      } else {
         ServerPlayer online = server.getPlayerList().getPlayer(uuid);
         if (online != null) {
            return online.getGameProfile().getName();
         } else {
            return server.getProfileCache() == null ? null : server.getProfileCache().get(uuid).<String>map(GameProfile::getName).orElse(null);
         }
      }
   }

   public static boolean containsUUID(UUID uuid) {
      return getLastKnownUsername(uuid) != null;
   }

   public static Map<UUID, String> getMap() {
      Map<UUID, String> out = new HashMap<>();
      MinecraftServer server = NetworkBridge.server();
      if (server != null) {
         for (ServerPlayer p : server.getPlayerList().getPlayers()) {
            out.put(p.getUUID(), p.getGameProfile().getName());
         }
      }

      return out;
   }
}
