package net.neoforged.neoforge.client.extensions;

public interface IGuiGraphicsExtension {
   public static final int DEFAULT_BACKGROUND_COLOR = 0xF0100010;
   public static final int DEFAULT_BORDER_COLOR_START = 0x505000FF;
   public static final int DEFAULT_BORDER_COLOR_END = 0x5028007F;
   public static final java.lang.String UNDO_CHAR = "\u21B6";
   public static final java.lang.String RESET_CHAR = "\u2604";
   public static final java.lang.String VALID = "\u2714";
   public static final java.lang.String INVALID = "\u2715";
   public static final int[] TEXT_COLOR_CODES = new int[]{0, 170, 43520, 43690, 11141120, 11141290, 16755200, 11184810, 5592405, 5592575, 5635925, 5636095, 16733525, 16733695, 16777045, 16777215,
      0, 42, 10752, 10794, 2752512, 2752554, 2763264, 2763306, 1381653, 1381695, 1392405, 1392447, 4134165, 4134207, 4144917, 4144959};
   public default int getColorFromFormattingCharacter(char p0, boolean p1) {
      return net.neoforged.neoforge.client.gui.ScreenUtils.getColorFromFormattingCharacter(p0, p1);
   }
   public default int drawScrollingString(net.minecraft.client.gui.Font p0, net.minecraft.network.chat.Component p1, int p2, int p3, int p4, int p5) {
      int room = p3 - p2;
      int textWidth = p0.width(p1);
      if (textWidth <= room) {
         return this.neobridge$self().drawString(p0, p1, p2, p4, p5);
      }
      net.minecraft.client.gui.components.AbstractWidget.renderScrollingString(this.neobridge$self(), p0, p1, p2, p4, p3, p4 + p0.lineHeight, p5);
      return room;
   }
   public default void blitWithBorder(net.minecraft.resources.ResourceLocation p0, int p1, int p2, int p3, int p4, int p5, int p6, int p7, int p8, int p9) {
      this.blitWithBorder(p0, p1, p2, p3, p4, p5, p6, p7, p8, p9, p9, p9, p9);
   }
   public default void blitWithBorder(net.minecraft.resources.ResourceLocation p0, int p1, int p2, int p3, int p4, int p5, int p6, int p7, int p8, int p9, int p10, int p11, int p12) {
      net.neoforged.neoforge.client.gui.ScreenUtils.tiled(p1, p2, p3, p4, p5, p6, p7, p8, p9, p10, p11, p12, (x, y, u, v, w, h) -> this.neobridge$self().blit(p0, x, y, u, v, w, h));
   }
   public default void blitInscribed(net.minecraft.resources.ResourceLocation p0, int p1, int p2, int p3, int p4, int p5, int p6) {
      this.blitInscribed(p0, p1, p2, p3, p4, p5, p6, true, true);
   }
   public default void blitInscribed(net.minecraft.resources.ResourceLocation p0, int p1, int p2, int p3, int p4, int p5, int p6, boolean p7, boolean p8) {
      net.neoforged.neoforge.client.gui.ScreenUtils.blitInscribed(this.neobridge$self(), p0, p1, p2, p3, p4, p5, p6, p7, p8);
   }
   private net.minecraft.client.gui.GuiGraphics neobridge$self() {
      return (net.minecraft.client.gui.GuiGraphics)this;
   }
}
