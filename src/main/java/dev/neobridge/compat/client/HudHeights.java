package dev.neobridge.compat.client;

/** Gui.leftHeight e rightHeight do NeoForge, vistos de outro mixin. */
public interface HudHeights {
   int neobridge$leftHeight();

   int neobridge$rightHeight();

   /** Uma barra desenhada: soma a altura dela. */
   void neobridge$occupy(net.minecraft.resources.ResourceLocation layer);
}
