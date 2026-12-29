package dev.neobridge.compat.client;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

/** O construtor Button(Builder) do NeoForge, que o vanilla nao tem: o JarPatcher desfaz o Builder nos argumentos do vanilla. So a thread de desenho. */
public interface ButtonParts {
   Button.Builder[] CURRENT = new Button.Builder[1];
   Tooltip[] TOOLTIP = new Tooltip[1];

   static int x(Button.Builder builder) {
      CURRENT[0] = builder;
      TOOLTIP[0] = builder.tooltip;
      return builder.x;
   }

   static int y() {
      return CURRENT[0].y;
   }

   static int width() {
      return CURRENT[0].width;
   }

   static int height() {
      return CURRENT[0].height;
   }

   static Component message() {
      return CURRENT[0].message;
   }

   static Button.OnPress onPress() {
      return CURRENT[0].onPress;
   }

   static Button.CreateNarration narration() {
      Button.CreateNarration narration = CURRENT[0].createNarration;
      CURRENT[0] = null;
      return narration;
   }

   static void applyTooltip(Button button) {
      if (TOOLTIP[0] != null) {
         button.setTooltip(TOOLTIP[0]);
         TOOLTIP[0] = null;
      }
   }
}
