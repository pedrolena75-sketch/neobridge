package net.neoforged.neoforge.client.extensions;

public interface IGuiGraphicsExtension {
   public static final int DEFAULT_BACKGROUND_COLOR = 0;
   public static final int DEFAULT_BORDER_COLOR_START = 0;
   public static final int DEFAULT_BORDER_COLOR_END = 0;
   public static final java.lang.String UNDO_CHAR = null;
   public static final java.lang.String RESET_CHAR = null;
   public static final java.lang.String VALID = null;
   public static final java.lang.String INVALID = null;
   public static final int[] TEXT_COLOR_CODES = null;
   public default int getColorFromFormattingCharacter(char p0, boolean p1) {
      return 0;
   }
   public default int drawScrollingString(net.minecraft.client.gui.Font p0, net.minecraft.network.chat.Component p1, int p2, int p3, int p4, int p5) {
      return 0;
   }
   public default void blitWithBorder(net.minecraft.resources.ResourceLocation p0, int p1, int p2, int p3, int p4, int p5, int p6, int p7, int p8, int p9) {
   }
   public default void blitWithBorder(net.minecraft.resources.ResourceLocation p0, int p1, int p2, int p3, int p4, int p5, int p6, int p7, int p8, int p9, int p10, int p11, int p12) {
   }
   public default void blitInscribed(net.minecraft.resources.ResourceLocation p0, int p1, int p2, int p3, int p4, int p5, int p6) {
   }
   public default void blitInscribed(net.minecraft.resources.ResourceLocation p0, int p1, int p2, int p3, int p4, int p5, int p6, boolean p7, boolean p8) {
   }
}
