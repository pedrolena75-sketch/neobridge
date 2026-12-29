package dev.neobridge.client;

import dev.neobridge.event.BridgeEventBus;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.bus.api.Event;
import net.neoforged.bus.api.ICancellableEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;

/**
 * Teclado e rato dentro de um ecra. O Pre cancelado conta como tratado. O Post das teclas, das letras, da roda e do
 * arrastar so corre quando o ecra nao tratou, para um atalho de um mod nao disparar enquanto se escreve num campo; o
 * dos botoes do rato corre sempre e pode mudar o resultado.
 */
public final class ScreenHooks {
   private ScreenHooks() {
   }

   private static boolean listens(Class<? extends Event> type) {
      return ((BridgeEventBus)NeoForge.EVENT_BUS).hasListeners(type);
   }

   private static boolean canceled(Event event) {
      return ((ICancellableEvent)NeoForge.EVENT_BUS.post(event)).isCanceled();
   }

   public static boolean mousePressed(Screen screen, double x, double y, int button, BooleanSupplier vanilla) {
      if (listens(ScreenEvent.MouseButtonPressed.Pre.class) && canceled(new ScreenEvent.MouseButtonPressed.Pre(screen, x, y, button))) {
         return true;
      }

      boolean handled = vanilla.getAsBoolean();
      return listens(ScreenEvent.MouseButtonPressed.Post.class)
         ? NeoForge.EVENT_BUS.post(new ScreenEvent.MouseButtonPressed.Post(screen, x, y, button, handled)).getClickResult()
         : handled;
   }

   public static boolean mouseReleased(Screen screen, double x, double y, int button, BooleanSupplier vanilla) {
      if (listens(ScreenEvent.MouseButtonReleased.Pre.class) && canceled(new ScreenEvent.MouseButtonReleased.Pre(screen, x, y, button))) {
         return true;
      }

      boolean handled = vanilla.getAsBoolean();
      return listens(ScreenEvent.MouseButtonReleased.Post.class)
         ? NeoForge.EVENT_BUS.post(new ScreenEvent.MouseButtonReleased.Post(screen, x, y, button, handled)).getReleaseResult()
         : handled;
   }

   public static boolean mouseDragged(Screen screen, double x, double y, int button, double dragX, double dragY, BooleanSupplier vanilla) {
      if (listens(ScreenEvent.MouseDragged.Pre.class) && canceled(new ScreenEvent.MouseDragged.Pre(screen, x, y, button, dragX, dragY))) {
         return true;
      }

      boolean handled = vanilla.getAsBoolean();
      if (!handled && listens(ScreenEvent.MouseDragged.Post.class)) {
         NeoForge.EVENT_BUS.post(new ScreenEvent.MouseDragged.Post(screen, x, y, button, dragX, dragY));
      }

      return handled;
   }

   public static boolean mouseScrolled(Screen screen, double x, double y, double scrollX, double scrollY, BooleanSupplier vanilla) {
      if (listens(ScreenEvent.MouseScrolled.Pre.class) && canceled(new ScreenEvent.MouseScrolled.Pre(screen, x, y, scrollX, scrollY))) {
         return true;
      }

      boolean handled = vanilla.getAsBoolean();
      if (!handled && listens(ScreenEvent.MouseScrolled.Post.class)) {
         NeoForge.EVENT_BUS.post(new ScreenEvent.MouseScrolled.Post(screen, x, y, scrollX, scrollY));
      }

      return handled;
   }

   public static boolean keyPressed(Screen screen, int key, int scanCode, int modifiers, BooleanSupplier vanilla) {
      return listens(ScreenEvent.KeyPressed.Pre.class) && canceled(new ScreenEvent.KeyPressed.Pre(screen, key, scanCode, modifiers))
         || vanilla.getAsBoolean()
         || listens(ScreenEvent.KeyPressed.Post.class) && canceled(new ScreenEvent.KeyPressed.Post(screen, key, scanCode, modifiers));
   }

   public static boolean keyReleased(Screen screen, int key, int scanCode, int modifiers, BooleanSupplier vanilla) {
      return listens(ScreenEvent.KeyReleased.Pre.class) && canceled(new ScreenEvent.KeyReleased.Pre(screen, key, scanCode, modifiers))
         || vanilla.getAsBoolean()
         || listens(ScreenEvent.KeyReleased.Post.class) && canceled(new ScreenEvent.KeyReleased.Post(screen, key, scanCode, modifiers));
   }

   public static boolean charTyped(Screen screen, char codePoint, int modifiers, BooleanSupplier vanilla) {
      if (listens(ScreenEvent.CharacterTyped.Pre.class) && canceled(new ScreenEvent.CharacterTyped.Pre(screen, codePoint, modifiers))) {
         return true;
      }

      boolean handled = vanilla.getAsBoolean();
      if (!handled && listens(ScreenEvent.CharacterTyped.Post.class)) {
         NeoForge.EVENT_BUS.post(new ScreenEvent.CharacterTyped.Post(screen, codePoint, modifiers));
      }

      return handled;
   }
}
