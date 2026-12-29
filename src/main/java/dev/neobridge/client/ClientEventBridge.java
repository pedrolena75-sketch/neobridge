package dev.neobridge.client;

import dev.neobridge.event.BridgeEventBus;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientEntityEvents.Unload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Join;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AfterInit;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.AfterRender;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.BeforeInit;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents.BeforeRender;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;

final class ClientEventBridge {
   private ClientEventBridge() {
   }

   static void install() {
      BridgeEventBus bus = (BridgeEventBus)NeoForge.EVENT_BUS;
      ClientPlayConnectionEvents.JOIN
         .register((Join)(handler, sender, client) -> {
            if (!client.hasSingleplayerServer()) {
               dev.neobridge.NeoModManager.useLocalServerConfigs();
            }

            bus.post(new ClientPlayerNetworkEvent.LoggingIn(client.gameMode, client.player, handler.getConnection()));
         });
      ClientPlayConnectionEvents.DISCONNECT
         .register((Disconnect)(handler, client) -> {
            bus.post(new ClientPlayerNetworkEvent.LoggingOut(client.gameMode, client.player, handler.getConnection()));
            if (!client.hasSingleplayerServer()) {
               dev.neobridge.NeoModManager.dropSyncedConfigs();
            }
         });
      ClientEntityEvents.ENTITY_UNLOAD.register((Unload)(entity, level) -> {
         if (bus.hasListeners(EntityLeaveLevelEvent.class)) {
            bus.post(new EntityLeaveLevelEvent(entity, level));
         }
      });
      ScreenEvents.BEFORE_INIT.register((BeforeInit)(client, screen, width, height) -> {
         if (bus.hasListeners(ScreenEvent.Init.Pre.class)) {
            bus.post(new ScreenEvent.Init.Pre(screen, children(screen), add(screen), remove(screen)));
         }
      });
      ScreenEvents.AFTER_INIT.register((AfterInit)(client, screen, width, height) -> {
         if (bus.hasListeners(ScreenEvent.Init.Post.class)) {
            bus.post(new ScreenEvent.Init.Post(screen, children(screen), add(screen), remove(screen)));
         }

         installScreenInput(bus, screen);
         ScreenEvents.beforeRender(screen).register((BeforeRender)(s, graphics, mouseX, mouseY, delta) -> {
            if (bus.hasListeners(ScreenEvent.Render.Pre.class)) {
               bus.post(new ScreenEvent.Render.Pre(s, graphics, mouseX, mouseY, delta));
            }
         });
         ScreenEvents.afterRender(screen).register((AfterRender)(s, graphics, mouseX, mouseY, delta) -> {
            if (bus.hasListeners(ScreenEvent.Render.Post.class)) {
               bus.post(new ScreenEvent.Render.Post(s, graphics, mouseX, mouseY, delta));
            }
         });
      });
   }

   /** Teclado/rato dentro de ecras (ScreenEvent.KeyPressed, MouseButtonPressed, ...), via ScreenKeyboardEvents/ScreenMouseEvents. */
   private static void installScreenInput(BridgeEventBus bus, Screen screen) {
      net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents.allowKeyPress(screen)
         .register((s, key, scancode, mods) -> !bus.hasListeners(ScreenEvent.KeyPressed.Pre.class) || !bus.post(new ScreenEvent.KeyPressed.Pre(s, key, scancode, mods)).isCanceled());
      net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents.afterKeyPress(screen).register((s, key, scancode, mods) -> {
         if (bus.hasListeners(ScreenEvent.KeyPressed.Post.class)) {
            bus.post(new ScreenEvent.KeyPressed.Post(s, key, scancode, mods));
         }
      });
      net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents.allowKeyRelease(screen)
         .register((s, key, scancode, mods) -> !bus.hasListeners(ScreenEvent.KeyReleased.Pre.class) || !bus.post(new ScreenEvent.KeyReleased.Pre(s, key, scancode, mods)).isCanceled());
      net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents.allowMouseClick(screen)
         .register((s, x, y, button) -> !bus.hasListeners(ScreenEvent.MouseButtonPressed.Pre.class) || !bus.post(new ScreenEvent.MouseButtonPressed.Pre(s, x, y, button)).isCanceled());
      net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents.afterMouseClick(screen).register((s, x, y, button) -> {
         if (bus.hasListeners(ScreenEvent.MouseButtonPressed.Post.class)) {
            bus.post(new ScreenEvent.MouseButtonPressed.Post(s, x, y, button, true));
         }
      });
      net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents.allowMouseRelease(screen)
         .register((s, x, y, button) -> !bus.hasListeners(ScreenEvent.MouseButtonReleased.Pre.class) || !bus.post(new ScreenEvent.MouseButtonReleased.Pre(s, x, y, button)).isCanceled());
      net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents.allowMouseScroll(screen)
         .register((s, x, y, h, v) -> !bus.hasListeners(ScreenEvent.MouseScrolled.Pre.class) || !bus.post(new ScreenEvent.MouseScrolled.Pre(s, x, y, h, v)).isCanceled());
      net.fabricmc.fabric.api.client.screen.v1.ScreenKeyboardEvents.afterKeyRelease(screen).register((s, key, scancode, mods) -> {
         if (bus.hasListeners(ScreenEvent.KeyReleased.Post.class)) {
            bus.post(new ScreenEvent.KeyReleased.Post(s, key, scancode, mods));
         }
      });
      net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents.afterMouseRelease(screen).register((s, x, y, button) -> {
         if (bus.hasListeners(ScreenEvent.MouseButtonReleased.Post.class)) {
            bus.post(new ScreenEvent.MouseButtonReleased.Post(s, x, y, button, true));
         }
      });
      net.fabricmc.fabric.api.client.screen.v1.ScreenMouseEvents.afterMouseScroll(screen).register((s, x, y, h, v) -> {
         if (bus.hasListeners(ScreenEvent.MouseScrolled.Post.class)) {
            bus.post(new ScreenEvent.MouseScrolled.Post(s, x, y, h, v));
         }
      });
   }

   private static List<GuiEventListener> children(Screen screen) {
      return new ArrayList<>(screen.children());
   }

   private static Consumer<GuiEventListener> add(Screen screen) {
      return l -> {
         if (l instanceof AbstractWidget w) {
            Screens.getButtons(screen).add(w);
         }
      };
   }

   private static Consumer<GuiEventListener> remove(Screen screen) {
      return l -> {
         if (l instanceof AbstractWidget w) {
            Screens.getButtons(screen).remove(w);
         }
      };
   }
}
