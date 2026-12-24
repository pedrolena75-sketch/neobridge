package net.neoforged.neoforge.client.extensions;

public interface IFontExtension {
   public static final net.minecraft.network.chat.FormattedText ELLIPSIS = null;
   public abstract net.minecraft.client.gui.Font self();
   public default net.minecraft.network.chat.FormattedText ellipsize(net.minecraft.network.chat.FormattedText p0, int p1) {
      return (net.minecraft.network.chat.FormattedText)dev.neobridge.runtime.LateLink.stub(net.minecraft.network.chat.FormattedText.class, this, IFontExtension.class, "net/neoforged/neoforge/client/extensions/IFontExtension", "ellipsize");
   }
}
