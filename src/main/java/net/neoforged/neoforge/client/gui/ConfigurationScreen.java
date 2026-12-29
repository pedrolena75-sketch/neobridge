/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.client.gui;

import java.nio.file.Files;
import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.CommonComponents;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.config.ModConfig;

/** Ecra de configuracao simples: lista os ficheiros de config do mod e permite abri-los no editor do sistema. */
public class ConfigurationScreen extends Screen {
   private final ModContainer mod;
   private final Screen parent;

   public ConfigurationScreen(ModContainer mod, Screen parent) {
      super(Component.literal(mod.neobridge$displayName()));
      this.mod = mod;
      this.parent = parent;
   }

   @Override
   protected void init() {
      int y = this.height / 4;
      for (ModConfig config : this.mod.neobridge$configs()) {
         this.addRenderableWidget(
            Button.builder(Component.literal(config.getFileName()), b -> {
                  if (Files.exists(config.getFullPath())) {
                     Util.getPlatform().openFile(config.getFullPath().toFile());
                  }
               })
               .bounds(this.width / 2 - 100, y, 200, 20)
               .build()
         );
         y += 24;
      }

      this.addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> this.onClose()).bounds(this.width / 2 - 100, this.height - 40, 200, 20).build());
   }

   @Override
   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      super.render(graphics, mouseX, mouseY, partialTick);
      graphics.drawCenteredString(this.font, this.title, this.width / 2, 20, 0xFFFFFF);
   }

   @Override
   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }
}
