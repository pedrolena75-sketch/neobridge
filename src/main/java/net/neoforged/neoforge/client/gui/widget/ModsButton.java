/*
 * Copyright (c) NeoForged and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.client.gui.widget;

public class ModsButton extends net.minecraft.client.gui.components.Button {
   private static final net.minecraft.resources.ResourceLocation VERSION_CHECK_ICONS = null;
   private net.neoforged.fml.VersionChecker.Status showNotification;
   private boolean hasCheckedForUpdates;
   public ModsButton(net.minecraft.client.gui.components.Button.Builder p0) {
      super(0, 0, 0, 0, (net.minecraft.network.chat.Component)null, (net.minecraft.client.gui.components.Button.OnPress)null, (net.minecraft.client.gui.components.Button.CreateNarration)null);
   }
   protected void renderWidget(net.minecraft.client.gui.GuiGraphics p0, int p1, int p2, float p3) {
   }
}
