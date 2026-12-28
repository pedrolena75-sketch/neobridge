package net.neoforged.neoforge.client.gui;

public class ScreenUtils {
   public static final int DEFAULT_BACKGROUND_COLOR = 0xF0100010;
   public static final int DEFAULT_BORDER_COLOR_START = 0x505000FF;
   public static final int DEFAULT_BORDER_COLOR_END = 0x5028007F;
   public static final java.lang.String UNDO_CHAR = "\u21B6";
   public static final java.lang.String RESET_CHAR = "\u2604";
   public static final java.lang.String VALID = "\u2714";
   public static final java.lang.String INVALID = "\u2715";
   public static int[] TEXT_COLOR_CODES = net.neoforged.neoforge.client.extensions.IGuiGraphicsExtension.TEXT_COLOR_CODES;
   public ScreenUtils() {
   }
   public static int getColorFromFormattingCharacter(char p0, boolean p1) {
      int index = "0123456789abcdef".indexOf(Character.toLowerCase(p0));
      return index < 0 ? 0xFFFFFF : TEXT_COLOR_CODES[p1 ? index : index + 16];
   }
   public static void blitWithBorder(net.minecraft.client.gui.GuiGraphics p0, int p1, int p2, int p3, int p4, int p5, int p6, int p7, int p8, int p9, float p10) {
      blitWithBorder(p0, p1, p2, p3, p4, p5, p6, p7, p8, p9, p9, p9, p9, p10);
   }
   public static void blitWithBorder(net.minecraft.client.gui.GuiGraphics p0, net.minecraft.resources.ResourceLocation p1, int p2, int p3, int p4, int p5, int p6, int p7, int p8, int p9, int p10, float p11) {
      blitWithBorder(p0, p1, p2, p3, p4, p5, p6, p7, p8, p9, p10, p10, p10, p10, p11);
   }
   public static void blitWithBorder(net.minecraft.client.gui.GuiGraphics p0, net.minecraft.resources.ResourceLocation p1, int p2, int p3, int p4, int p5, int p6, int p7, int p8, int p9, int p10, int p11, int p12, int p13, float p14) {
      com.mojang.blaze3d.systems.RenderSystem.setShaderTexture(0, p1);
      blitWithBorder(p0, p2, p3, p4, p5, p6, p7, p8, p9, p10, p11, p12, p13, p14);
   }
   public static void blitWithBorder(net.minecraft.client.gui.GuiGraphics p0, int p1, int p2, int p3, int p4, int p5, int p6, int p7, int p8, int p9, int p10, int p11, int p12, float p13) {
      com.mojang.blaze3d.systems.RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      com.mojang.blaze3d.systems.RenderSystem.enableBlend();
      com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
      tiled(p1, p2, p3, p4, p5, p6, p7, p8, p9, p10, p11, p12, (x, y, u, v, w, h) -> drawTexturedModalRect(p0, x, y, u, v, w, h, p13));
   }
   public static void drawTexturedModalRect(net.minecraft.client.gui.GuiGraphics p0, int p1, int p2, int p3, int p4, int p5, int p6, float p7) {
      com.mojang.blaze3d.systems.RenderSystem.setShader(net.minecraft.client.renderer.GameRenderer::getPositionTexShader);
      org.joml.Matrix4f pose = p0.pose().last().pose();
      com.mojang.blaze3d.vertex.BufferBuilder buffer = com.mojang.blaze3d.vertex.Tesselator.getInstance().begin(com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_TEX);
      float scale = 1.0F / 256.0F;
      buffer.addVertex(pose, p1, p2 + p6, p7).setUv(p3 * scale, (p4 + p6) * scale);
      buffer.addVertex(pose, p1 + p5, p2 + p6, p7).setUv((p3 + p5) * scale, (p4 + p6) * scale);
      buffer.addVertex(pose, p1 + p5, p2, p7).setUv((p3 + p5) * scale, p4 * scale);
      buffer.addVertex(pose, p1, p2, p7).setUv(p3 * scale, p4 * scale);
      com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(buffer.buildOrThrow());
   }
   public static void drawGradientRect(org.joml.Matrix4f p0, int p1, int p2, int p3, int p4, int p5, int p6, int p7) {
      com.mojang.blaze3d.systems.RenderSystem.enableDepthTest();
      com.mojang.blaze3d.systems.RenderSystem.enableBlend();
      com.mojang.blaze3d.systems.RenderSystem.defaultBlendFunc();
      com.mojang.blaze3d.systems.RenderSystem.setShader(net.minecraft.client.renderer.GameRenderer::getPositionColorShader);
      com.mojang.blaze3d.vertex.BufferBuilder buffer = com.mojang.blaze3d.vertex.Tesselator.getInstance().begin(com.mojang.blaze3d.vertex.VertexFormat.Mode.QUADS, com.mojang.blaze3d.vertex.DefaultVertexFormat.POSITION_COLOR);
      buffer.addVertex(p0, p4, p3, p1).setColor(p6);
      buffer.addVertex(p0, p2, p3, p1).setColor(p6);
      buffer.addVertex(p0, p2, p5, p1).setColor(p7);
      buffer.addVertex(p0, p4, p5, p1).setColor(p7);
      com.mojang.blaze3d.vertex.BufferUploader.drawWithShader(buffer.buildOrThrow());
      com.mojang.blaze3d.systems.RenderSystem.disableBlend();
   }
   public static void blitInscribed(net.minecraft.client.gui.GuiGraphics p0, net.minecraft.resources.ResourceLocation p1, int p2, int p3, int p4, int p5, int p6, int p7) {
      blitInscribed(p0, p1, p2, p3, p4, p5, p6, p7, true, true);
   }
   public static void blitInscribed(net.minecraft.client.gui.GuiGraphics p0, net.minecraft.resources.ResourceLocation p1, int p2, int p3, int p4, int p5, int p6, int p7, boolean p8, boolean p9) {
      int width = p4;
      int height = p5;
      if (p6 * p5 > p7 * p4) {
         height = p4 * p7 / p6;
      } else {
         width = p5 * p6 / p7;
      }
      int x = p8 ? p2 + (p4 - width) / 2 : p2;
      int y = p9 ? p3 + (p5 - height) / 2 : p3;
      p0.blit(p1, x, y, width, height, 0.0F, 0.0F, p6, p7, p6, p7);
   }

   /** Cantos a tamanho certo, e as bordas e o meio repetidos ate encher. A textura so tem {@code textureWidth} por {@code textureHeight}. */
   public static void tiled(
      int x, int y, int u, int v, int width, int height, int textureWidth, int textureHeight, int top, int bottom, int left, int right, Piece piece
   ) {
      int[] columns = {left, width - left - right, right};
      int[] rows = {top, height - top - bottom, bottom};
      int[] tileWidths = {left, textureWidth - left - right, right};
      int[] tileHeights = {top, textureHeight - top - bottom, bottom};
      int dy = y;
      int dv = v;
      for (int row = 0; row < 3; row++) {
         int dx = x;
         int du = u;
         for (int column = 0; column < 3; column++) {
            for (int oy = 0; tileHeights[row] > 0 && oy < rows[row]; oy += tileHeights[row]) {
               for (int ox = 0; tileWidths[column] > 0 && ox < columns[column]; ox += tileWidths[column]) {
                  piece.draw(dx + ox, dy + oy, du, dv, Math.min(tileWidths[column], columns[column] - ox), Math.min(tileHeights[row], rows[row] - oy));
               }
            }
            dx += columns[column];
            du += tileWidths[column];
         }
         dy += rows[row];
         dv += tileHeights[row];
      }
   }

   @FunctionalInterface
   public interface Piece {
      void draw(int x, int y, int u, int v, int width, int height);
   }
}
