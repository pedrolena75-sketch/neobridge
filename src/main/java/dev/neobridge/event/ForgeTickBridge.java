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
         if (bus.hasListeners(TickEvent.ServerTickEvent.Pre.class)) {
            bus.post(new TickEvent.ServerTickEvent.Pre(e::hasTime, e.getServer()));
         }
      });
      bus.addListener(net.neoforged.neoforge.event.tick.ServerTickEvent.Post.class, e -> {
         if (bus.hasListeners(TickEvent.ServerTickEvent.Post.class)) {
            bus.post(new TickEvent.ServerTickEvent.Post(e::hasTime, e.getServer()));
         }
      });
      bus.addListener(net.neoforged.neoforge.event.tick.LevelTickEvent.Pre.class, e -> {
         if (bus.hasListeners(TickEvent.LevelTickEvent.Pre.class)) {
            bus.post(new TickEvent.LevelTickEvent.Pre(side(e.getLevel()), e.getLevel(), e::hasTime));
         }
      });
      bus.addListener(net.neoforged.neoforge.event.tick.LevelTickEvent.Post.class, e -> {
         if (bus.hasListeners(TickEvent.LevelTickEvent.Post.class)) {
            bus.post(new TickEvent.LevelTickEvent.Post(side(e.getLevel()), e.getLevel(), e::hasTime));
         }
      });
      bus.addListener(net.neoforged.neoforge.event.tick.PlayerTickEvent.Pre.class, e -> {
         if (bus.hasListeners(TickEvent.PlayerTickEvent.Pre.class)) {
            bus.post(new TickEvent.PlayerTickEvent.Pre(e.getEntity()));
         }
      });
      bus.addListener(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post.class, e -> {
         if (bus.hasListeners(TickEvent.PlayerTickEvent.Post.class)) {
            bus.post(new TickEvent.PlayerTickEvent.Post(e.getEntity()));
         }
      });
   }

   /** Cliente: o tick do jogo e o de desenho. */
   public static void installClient() {
      BridgeEventBus bus = bus();
      bus.addListener(net.neoforged.neoforge.client.event.ClientTickEvent.Pre.class, e -> {
         if (bus.hasListeners(TickEvent.ClientTickEvent.Pre.class)) {
            bus.post(new TickEvent.ClientTickEvent.Pre());
         }
      });
      bus.addListener(net.neoforged.neoforge.client.event.ClientTickEvent.Post.class, e -> {
         if (bus.hasListeners(TickEvent.ClientTickEvent.Post.class)) {
            bus.post(new TickEvent.ClientTickEvent.Post());
         }
      });
      bus.addListener(net.neoforged.neoforge.client.event.RenderFrameEvent.Pre.class, e -> {
         if (bus.hasListeners(TickEvent.RenderTickEvent.Pre.class)) {
            bus.post(new TickEvent.RenderTickEvent.Pre(e.getPartialTick()));
         }
      });
      bus.addListener(net.neoforged.neoforge.client.event.RenderFrameEvent.Post.class, e -> {
         if (bus.hasListeners(TickEvent.RenderTickEvent.Post.class)) {
            bus.post(new TickEvent.RenderTickEvent.Post(e.getPartialTick()));
         }
      });
   }

   private static LogicalSide side(net.minecraft.world.level.Level level) {
      return level.isClientSide ? LogicalSide.CLIENT : LogicalSide.SERVER;
   }
}
