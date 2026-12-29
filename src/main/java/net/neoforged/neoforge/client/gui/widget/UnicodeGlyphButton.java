/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.client.gui.widget;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.FormattedText;
import net.minecraft.util.Mth;

/** Botao com um simbolo, em escala propria, a esquerda do texto. */
public class UnicodeGlyphButton extends ExtendedButton {
   private static final int MARGIN = 3;
   public String glyph;
   public float glyphScale;

   public UnicodeGlyphButton(int x, int y, int width, int height, Component text, String glyph, float glyphScale, Button.OnPress onPress) {
      super(x, y, width, height, text, onPress);
      this.glyph = glyph;
      this.glyphScale = glyphScale;
   }

   @Override
   public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      Font font = Minecraft.getInstance().font;
      RenderSystem.enableBlend();
      graphics.blitSprite(net.minecraft.client.renderer.RenderType::guiTextured, SPRITES.get(this.active, this.isHoveredOrFocused()), this.getX(), this.getY(), this.getWidth(), this.getHeight(), net.minecraft.util.ARGB.white(this.alpha));

      int color = (this.active ? 0xFFFFFF : 0xA0A0A0) | Mth.ceil(this.alpha * 255.0F) << 24;
      int glyphWidth = (int)(font.width(this.glyph) * this.glyphScale);
      FormattedText text = this.getMessage();
      int room = this.getWidth() - 2 * MARGIN - glyphWidth;
      if (font.width(text) > room) {
         text = FormattedText.composite(font.substrByWidth(text, Math.max(0, room - font.width("..."))), FormattedText.of("..."));
      }
      int left = this.getX() + (this.getWidth() - glyphWidth - font.width(text)) / 2;

      graphics.pose().pushPose();
      graphics.pose().translate(left, this.getY() + (this.getHeight() - font.lineHeight * this.glyphScale) / 2.0F, 0.0F);
      graphics.pose().scale(this.glyphScale, this.glyphScale, 1.0F);
      graphics.drawString(font, this.glyph, 0, 0, color);
      graphics.pose().popPose();
      graphics.drawString(font, net.minecraft.locale.Language.getInstance().getVisualOrder(text), left + glyphWidth, this.getY() + (this.getHeight() - 8) / 2, color);
   }
}
