package dev.neobridge.ext;

import dev.neobridge.event.BridgeEventBus;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.GameRules;
import net.neoforged.neoforge.event.EventHooks;
import net.neoforged.neoforge.event.entity.EntityMobGriefingEvent;

/** A regra mobGriefing, com a palavra dos mods (EntityMobGriefingEvent) quando se sabe quem estraga. */
public final class Grief {
   private Grief() {
   }

   public static boolean ask(boolean rule, GameRules.Key<?> key, Entity who) {
      return key == GameRules.RULE_MOBGRIEFING && who != null && who.level() instanceof ServerLevel level && BridgeEventBus.heard(EntityMobGriefingEvent.class)
         ? EventHooks.canEntityGrief(level, who)
         : rule;
   }
}
