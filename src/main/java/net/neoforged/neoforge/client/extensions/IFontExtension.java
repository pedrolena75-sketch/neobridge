package net.neoforged.neoforge.client.extensions;

public interface IFontExtension {
   public static final net.minecraft.network.chat.FormattedText ELLIPSIS = null;
   public abstract net.minecraft.client.gui.Font self();
   public default net.minecraft.network.chat.FormattedText ellipsize(net.minecraft.network.chat.FormattedText p0, int p1) {
      return null;
   }
}
