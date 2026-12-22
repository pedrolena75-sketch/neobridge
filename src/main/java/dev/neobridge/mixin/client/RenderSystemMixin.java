package dev.neobridge.mixin.client;

import com.mojang.blaze3d.systems.RenderSystem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Os mods NeoForge sao construidos quando os mods Fabric iniciam, antes de o jogo abrir a janela; no NeoForge a janela
 * ja existe nessa altura. Um TextureAtlas criado no construtor de um mod (ex.: as texturas de GUI do CodeChickenLib,
 * pelo Brandon's Core) pergunta ao OpenGL o tamanho maximo de textura sem contexto, e o driver rebentava a JVM
 * (EXCEPTION_ACCESS_VIOLATION em lwjgl_opengl). Sem contexto devolve-se um limite seguro, sem o guardar: com a janela
 * aberta o vanilla mede o valor real como sempre.
 */
@Mixin(RenderSystem.class)
abstract class RenderSystemMixin {
   // o blaze3d nao e ofuscado: o nome e o mesmo em todos os mapeamentos
   @Inject(method = "maxSupportedTextureSize", at = @At("HEAD"), cancellable = true, remap = false)
   private static void neobridge$beforeWindow(CallbackInfoReturnable<Integer> cir) {
      if (!neobridge$hasContext()) {
         cir.setReturnValue(8192);
      }
   }

   @Unique
   private static boolean neobridge$hasContext() {
      try {
         return org.lwjgl.opengl.GL.getCapabilities() != null;
      } catch (IllegalStateException noContext) {
         return false;
      }
   }
}
