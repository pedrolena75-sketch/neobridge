package dev.neobridge.mixin.client;

import net.minecraft.client.renderer.LevelRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** Tambem faz o ExtensionBridgePlugin correr nesta classe (metodos privados alargados por access transformers). */
@Mixin(LevelRenderer.class)
abstract class LevelRendererAccessMixin {
   @Shadow
   private int ticks;

   public int getTicks() {
      return this.ticks;
   }
}
