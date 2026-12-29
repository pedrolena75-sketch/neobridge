/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.client.gui.widget;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;

public class ExtendedButton extends Button {
   public ExtendedButton(int x, int y, int width, int height, Component text, Button.OnPress onPress) {
      this(x, y, width, height, text, onPress, DEFAULT_NARRATION);
   }

   public ExtendedButton(int x, int y, int width, int height, Component text, Button.OnPress onPress, Button.CreateNarration narration) {
      super(x, y, width, height, text, onPress, narration);
   }

   public ExtendedButton(Button.Builder builder) {
      this(builder.x, builder.y, builder.width, builder.height, builder.message, builder.onPress, builder.createNarration);
      this.setTooltip(builder.tooltip);
   }

   /** Publico aqui e protegido no vanilla: ha mods que o chamam de fora. */
   @Override
   public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.renderWidget(graphics, mouseX, mouseY, partialTick);
   }
}
