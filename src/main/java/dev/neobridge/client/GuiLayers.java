package dev.neobridge.client;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Iterator;
import java.util.function.BiConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;

/** Ecras por cima uns dos outros (pushGuiLayer): fechar o de cima volta ao de baixo, que entretanto continua desenhado. */
public final class GuiLayers {
   /** Os que estao por baixo do ecra atual; o primeiro e o mais proximo dele. */
   private static final Deque<Screen> BELOW = new ArrayDeque<>();

   private GuiLayers() {
   }

   public static void push(Minecraft minecraft, Screen screen) {
      if (minecraft.screen == null) {
         minecraft.setScreen(screen);
         return;
      }

      BELOW.push(minecraft.screen);
      minecraft.screen = screen;
      screen.added();
      screen.init(minecraft, minecraft.getWindow().getGuiScaledWidth(), minecraft.getWindow().getGuiScaledHeight());
      minecraft.getNarrator().sayNow(screen.getNarrationMessage());
   }

   public static void pop(Minecraft minecraft) {
      if (BELOW.isEmpty()) {
         minecraft.setScreen(null);
         return;
      }

      if (minecraft.screen != null) {
         minecraft.screen.removed();
      }

      minecraft.screen = BELOW.pop();
      minecraft.getNarrator().sayNow(minecraft.screen.getNarrationMessage());
   }

   public static boolean any() {
      return !BELOW.isEmpty();
   }

   /** Um ecra novo a serio tira todos os que estavam empilhados. */
   public static void clear() {
      while (!BELOW.isEmpty()) {
         BELOW.pop().removed();
      }
   }

   public static void resize(Minecraft minecraft, int width, int height) {
      BELOW.forEach(screen -> screen.resize(minecraft, width, height));
   }

   /** Do mais fundo para o mais alto; entre eles limpa-se a profundidade, para os itens de um nao furarem o seguinte. */
   public static void renderBelow(GuiGraphics graphics, BiConsumer<Screen, Integer> render) {
      for (Iterator<Screen> layers = BELOW.descendingIterator(); layers.hasNext();) {
         // o rato fica fora do ecra: so o de cima lhe responde
         render.accept(layers.next(), Integer.MAX_VALUE);
         graphics.flush();
         RenderSystem.clear(256, Minecraft.ON_OSX);
      }
   }
}
