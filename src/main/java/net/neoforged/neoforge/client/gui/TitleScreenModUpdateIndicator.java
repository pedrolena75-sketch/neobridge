/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.gui;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.loading.ClientModLoader;
import net.neoforged.fml.VersionChecker.Status;
import net.neoforged.fml.loading.FMLConfig;
import net.neoforged.fml.loading.FMLConfig.ConfigValue;

public class TitleScreenModUpdateIndicator extends Screen {
   private static final ResourceLocation VERSION_CHECK_ICONS = ResourceLocation.fromNamespaceAndPath("forge", "textures/gui/version_check_icons.png");
   private final Button modButton;
   private Status showNotification = null;
   private boolean hasCheckedForUpdates = false;

   public TitleScreenModUpdateIndicator(Button modButton) {
      super(Component.translatable("forge.menu.updatescreen.title"));
      this.modButton = modButton;
   }

   @Override
   public void init() {
      if (!this.hasCheckedForUpdates) {
         if (this.modButton != null) {
            this.showNotification = ClientModLoader.checkForUpdates();
         }

         this.hasCheckedForUpdates = true;
      }
   }

   @Override
   public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
      if (this.showNotification != null && this.showNotification.shouldDraw() && FMLConfig.getBoolConfigValue(ConfigValue.VERSION_CHECK)) {
         int x = this.modButton.getX();
         int y = this.modButton.getY();
         int w = this.modButton.getWidth();
         int h = this.modButton.getHeight();
         guiGraphics.blit(
            RenderType::guiTextured,
            VERSION_CHECK_ICONS,
            x + w - (h / 2 + 4),
            y + (h / 2 - 4),
            (float)(this.showNotification.getSheetOffset() * 8),
            this.showNotification.isAnimated() && (System.currentTimeMillis() / 800L & 1L) == 1L ? 8.0F : 0.0F,
            8,
            8,
            64,
            16
         );
      }
   }

   public static TitleScreenModUpdateIndicator init(TitleScreen guiMainMenu, Button modButton) {
      TitleScreenModUpdateIndicator titleScreenModUpdateIndicator = new TitleScreenModUpdateIndicator(modButton);
      titleScreenModUpdateIndicator.init();
      return titleScreenModUpdateIndicator;
   }
}
