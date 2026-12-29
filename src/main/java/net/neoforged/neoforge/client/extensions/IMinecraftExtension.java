package net.neoforged.neoforge.client.extensions;

import java.util.Locale;
import net.minecraft.client.gui.screens.Screen;

public interface IMinecraftExtension {
   void pushGuiLayer(Screen screen);

   void popGuiLayer();

   Locale getLocale();
}
