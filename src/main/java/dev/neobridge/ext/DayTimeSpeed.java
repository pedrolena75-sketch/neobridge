package dev.neobridge.ext;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.payload.ClientboundCustomSetTimePayload;

/** A duracao do dia do NeoForge. Os mundos do servidor partilham a do level.dat; os outros tem a sua. */
public final class DayTimeSpeed {
   public float fraction;
   /** Quanto anda a hora em cada tick; negativo e o normal do jogo. */
   public float perTick = -1.0F;

   public interface Holder {
      DayTimeSpeed neobridge$dayTime();
   }

   public static DayTimeSpeed of(Level level) {
      return ((Holder)level).neobridge$dayTime();
   }

   public static void set(Level level, float perTick) {
      DayTimeSpeed speed = of(level);
      if (!(level instanceof ServerLevel server)) {
         speed.perTick = perTick;
      } else if (perTick != speed.perTick && perTick != 0.0F) {
         speed.perTick = perTick;
         server.getServer().forceTimeSynchronization();
      }
   }

   public long advance() {
      if (this.perTick < 0.0F) {
         return 1L;
      }

      float step = this.fraction + this.perTick;
      long whole = (long)step;
      this.fraction = step - whole;
      return whole;
   }

   /** A seguir ao pacote da hora do jogo, que nao leva a velocidade. */
   public static void send(ServerPlayer player, ServerLevel level) {
      if (ServerPlayNetworking.canSend(player, ClientboundCustomSetTimePayload.TYPE)) {
         DayTimeSpeed speed = of(level);
         ServerPlayNetworking.send(player, new ClientboundCustomSetTimePayload(
            level.getGameTime(), level.getDayTime(), level.getGameRules().getBoolean(GameRules.RULE_DAYLIGHT), speed.fraction, speed.perTick
         ));
      }
   }
}
