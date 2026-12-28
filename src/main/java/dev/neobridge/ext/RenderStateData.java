package dev.neobridge.ext;

/** Limpa o que os mods penduraram num render state, antes de ele servir para o fotograma seguinte. */
public interface RenderStateData {
   void neobridge$resetRenderData();
}
