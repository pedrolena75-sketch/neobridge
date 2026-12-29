/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.fml.earlydisplay;

/**
 * Ponte: a janela de arranque antecipado do FML. No NeoBridge quem desenha o arranque e o Fabric, por isso isto
 * so existe para o NeoForgeLoadingOverlay deles compilar; nenhum caminho vivo a constroi.
 */
public class DisplayWindow {
   public void close() {}

   public int getFramebufferTextureId() {
      return 0;
   }

   public void addMojangTexture(int textureId) {}

   public void addMojangTextureBlitter(java.util.function.IntSupplier blitter) {}
}
