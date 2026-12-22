package dev.neobridge.event;

import net.neoforged.fml.LogicalSide;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.TickEvent;

/**
 * Dispara o TickEvent do Forge por cima dos eventos de tick do NeoForge, que o NeoBridge ja dispara. So cria o evento
 * quando algum mod o ouve: isto corre a cada tick.
 */
public final class ForgeTickBridge {
   private ForgeTickBridge() {
   }

   private static BridgeEventBus bus() {
      return (BridgeEventBus)NeoForge.EVENT_BUS;
   }

   public static void install() {
      BridgeEventBus bus = bus();
      bus.addListener(net.neoforged.neoforge.event.tick.ServerTickEvent.Pre.class, e -> {
         if (bus.hasListeners(TickEvent.ServerTickEvent.class)) {
            bus.post(new TickEvent.ServerTickEvent(TickEvent.Phase.START, e::hasTime, e.getServer()));
         }
      });
      bus.addListener(net.neoforged.neoforge.event.tick.ServerTickEvent.Post.class, e -> {
         if (bus.hasListeners(TickEvent.ServerTickEvent.class)) {
            bus.post(new TickEvent.ServerTickEvent(TickEvent.Phase.END, e::hasTime, e.getServer()));
         }
      });
      bus.addListener(net.neoforged.neoforge.event.tick.LevelTickEvent.Pre.class, e -> {
         if (bus.hasListeners(TickEvent.LevelTickEvent.class)) {
            bus.post(new TickEvent.LevelTickEvent(side(e.getLevel()), TickEvent.Phase.START, e.getLevel(), e::hasTime));
         }
      });
      bus.addListener(net.neoforged.neoforge.event.tick.LevelTickEvent.Post.class, e -> {
         if (bus.hasListeners(TickEvent.LevelTickEvent.class)) {
            bus.post(new TickEvent.LevelTickEvent(side(e.getLevel()), TickEvent.Phase.END, e.getLevel(), e::hasTime));
         }
      });
      bus.addListener(net.neoforged.neoforge.event.tick.PlayerTickEvent.Pre.class, e -> {
         if (bus.hasListeners(TickEvent.PlayerTickEvent.class)) {
            bus.post(new TickEvent.PlayerTickEvent(TickEvent.Phase.START, e.getEntity()));
         }
      });
      bus.addListener(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post.class, e -> {
         if (bus.hasListeners(TickEvent.PlayerTickEvent.class)) {
            bus.post(new TickEvent.PlayerTickEvent(TickEvent.Phase.END, e.getEntity()));
         }
      });
   }

   /** Cliente: o tick do jogo e o de desenho. */
   public static void installClient() {
      BridgeEventBus bus = bus();
      bus.addListener(net.neoforged.neoforge.client.event.ClientTickEvent.Pre.class, e -> {
         if (bus.hasListeners(TickEvent.ClientTickEvent.class)) {
            bus.post(new TickEvent.ClientTickEvent(TickEvent.Phase.START));
         }
      });
      bus.addListener(net.neoforged.neoforge.client.event.ClientTickEvent.Post.class, e -> {
         if (bus.hasListeners(TickEvent.ClientTickEvent.class)) {
            bus.post(new TickEvent.ClientTickEvent(TickEvent.Phase.END));
         }
      });
      bus.addListener(net.neoforged.neoforge.client.event.RenderFrameEvent.Pre.class, e -> {
         if (bus.hasListeners(TickEvent.RenderTickEvent.class)) {
            bus.post(new TickEvent.RenderTickEvent(TickEvent.Phase.START, e.getPartialTick().getGameTimeDeltaPartialTick(false)));
         }
      });
      bus.addListener(net.neoforged.neoforge.client.event.RenderFrameEvent.Post.class, e -> {
         if (bus.hasListeners(TickEvent.RenderTickEvent.class)) {
            bus.post(new TickEvent.RenderTickEvent(TickEvent.Phase.END, e.getPartialTick().getGameTimeDeltaPartialTick(false)));
         }
      });
   }

   private static LogicalSide side(net.minecraft.world.level.Level level) {
      return level.isClientSide ? LogicalSide.CLIENT : LogicalSide.SERVER;
   }
}
