package net.neoforged.neoforge.client.extensions;

public interface IMinecraftExtension {
   public default void pushGuiLayer(net.minecraft.client.gui.screens.Screen p0) {
   }
   public default void popGuiLayer() {
   }
   public default java.util.Locale getLocale() {
      return (java.util.Locale)dev.neobridge.runtime.LateLink.stub(java.util.Locale.class, this, IMinecraftExtension.class, "net/neoforged/neoforge/client/extensions/IMinecraftExtension", "getLocale");
   }
}
