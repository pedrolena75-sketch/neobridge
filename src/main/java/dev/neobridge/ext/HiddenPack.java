package dev.neobridge.ext;

/** Pack.isHidden do NeoForge: o pacote existe, mas nao aparece no ecra de escolha. */
public interface HiddenPack {
   boolean neobridge$hidden();

   void neobridge$hide();
}
