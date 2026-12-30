package net.neoforged.neoforge.client.gui;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;

/** O sinal de "ha versoes novas" do menu do Forge. O NeoBridge nao procura versoes, por isso nunca acende. */
public class TitleScreenModUpdateIndicator extends Screen {
   public TitleScreenModUpdateIndicator(Button modButton) {
      super(Component.empty());
   }

   public static TitleScreenModUpdateIndicator init(TitleScreen titleScreen, Button modButton) {
      return new TitleScreenModUpdateIndicator(modButton);
   }

   @Override
   public void init() {
   }

   @Override
   public void render(net.minecraft.client.gui.GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
   }
}
