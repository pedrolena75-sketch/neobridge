/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.event;

import java.util.function.BooleanSupplier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.Event;
import net.neoforged.fml.LogicalSide;

/**
 * O TickEvent do Forge, um dos eventos mais usados pelos mods. O NeoForge partiu-o em varios eventos separados
 * (PlayerTickEvent, ServerTickEvent, ...) com Pre e Post em vez de um campo "phase". O NeoBridge dispara este por cima
 * desses (ver dev.neobridge.event.ForgeTickBridge), para os mods Forge continuarem a receber o que esperam.
 */
public class TickEvent extends Event {
   public final TickEvent.Type type;
   public final LogicalSide side;
   public final TickEvent.Phase phase;

   public TickEvent(TickEvent.Type type, LogicalSide side, TickEvent.Phase phase) {
      this.type = type;
      this.side = side;
      this.phase = phase;
   }

   public static enum Type {
      LEVEL,
      PLAYER,
      CLIENT,
      SERVER,
      RENDER;
   }

   public static enum Phase {
      START,
      END;
   }

   // No Forge atual cada um destes vem em Pre e Post; quem ouve so o de cima continua a receber os dois.
   public static class ServerTickEvent extends TickEvent {
      private final BooleanSupplier haveTime;
      private final MinecraftServer server;

      public ServerTickEvent(TickEvent.Phase phase, BooleanSupplier haveTime, MinecraftServer server) {
         super(TickEvent.Type.SERVER, LogicalSide.SERVER, phase);
         this.haveTime = haveTime;
         this.server = server;
      }

      public boolean haveTime() {
         return this.haveTime.getAsBoolean();
      }

      public MinecraftServer getServer() {
         return this.server;
      }

      public static class Pre extends TickEvent.ServerTickEvent {
         public Pre(BooleanSupplier haveTime, MinecraftServer server) {
            super(TickEvent.Phase.START, haveTime, server);
         }
      }

      public static class Post extends TickEvent.ServerTickEvent {
         public Post(BooleanSupplier haveTime, MinecraftServer server) {
            super(TickEvent.Phase.END, haveTime, server);
         }
      }
   }

   public static class ClientTickEvent extends TickEvent {
      public ClientTickEvent(TickEvent.Phase phase) {
         super(TickEvent.Type.CLIENT, LogicalSide.CLIENT, phase);
      }

      public static class Pre extends TickEvent.ClientTickEvent {
         public Pre() {
            super(TickEvent.Phase.START);
         }
      }

      public static class Post extends TickEvent.ClientTickEvent {
         public Post() {
            super(TickEvent.Phase.END);
         }
      }
   }

   public static class LevelTickEvent extends TickEvent {
      public final Level level;
      private final BooleanSupplier haveTime;

      public LevelTickEvent(LogicalSide side, TickEvent.Phase phase, Level level, BooleanSupplier haveTime) {
         super(TickEvent.Type.LEVEL, side, phase);
         this.level = level;
         this.haveTime = haveTime;
      }

      public boolean haveTime() {
         return this.haveTime.getAsBoolean();
      }

      public static class Pre extends TickEvent.LevelTickEvent {
         public Pre(LogicalSide side, Level level, BooleanSupplier haveTime) {
            super(side, TickEvent.Phase.START, level, haveTime);
         }
      }

      public static class Post extends TickEvent.LevelTickEvent {
         public Post(LogicalSide side, Level level, BooleanSupplier haveTime) {
            super(side, TickEvent.Phase.END, level, haveTime);
         }
      }
   }

   public static class PlayerTickEvent extends TickEvent {
      public final Player player;

      public PlayerTickEvent(TickEvent.Phase phase, Player player) {
         super(TickEvent.Type.PLAYER, player.level().isClientSide ? LogicalSide.CLIENT : LogicalSide.SERVER, phase);
         this.player = player;
      }

      public static class Pre extends TickEvent.PlayerTickEvent {
         public Pre(Player player) {
            super(TickEvent.Phase.START, player);
         }
      }

      public static class Post extends TickEvent.PlayerTickEvent {
         public Post(Player player) {
            super(TickEvent.Phase.END, player);
         }
      }
   }

   public static class RenderTickEvent extends TickEvent {
      public final float renderTickTime;
      private final net.minecraft.client.DeltaTracker timer;

      public RenderTickEvent(TickEvent.Phase phase, net.minecraft.client.DeltaTracker timer) {
         super(TickEvent.Type.RENDER, LogicalSide.CLIENT, phase);
         this.timer = timer;
         this.renderTickTime = timer.getGameTimeDeltaPartialTick(false);
      }

      public net.minecraft.client.DeltaTracker getTimer() {
         return this.timer;
      }

      public static class Pre extends TickEvent.RenderTickEvent {
         public Pre(net.minecraft.client.DeltaTracker timer) {
            super(TickEvent.Phase.START, timer);
         }
      }

      public static class Post extends TickEvent.RenderTickEvent {
         public Post(net.minecraft.client.DeltaTracker timer) {
            super(TickEvent.Phase.END, timer);
         }
      }
   }
}
