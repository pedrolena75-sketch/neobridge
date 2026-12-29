package dev.neobridge.client;

import com.mojang.blaze3d.platform.GlStateManager;
import dev.neobridge.NeoModManager;
import net.neoforged.neoforge.client.event.ConfigureMainRenderTargetEvent;
import org.lwjgl.opengl.GL32;

/**
 * Stencil no ecra principal, para os mods que o pedem no ConfigureMainRenderTargetEvent. O jogo copia a profundidade
 * entre ecras, e isso exige o mesmo formato: ou todos o tem, ou nenhum.
 */
public final class Stencil {
   /** Marca um ecra ja criado como tendo stencil, para o limpar com o resto. */
   public interface Target {
      void neobridge$useStencil();
   }

   private static Boolean enabled;

   private Stencil() {
   }

   public static boolean enabled() {
      if (enabled == null) {
         ConfigureMainRenderTargetEvent event = new ConfigureMainRenderTargetEvent();
         NeoModManager.postToAll(c -> event, "configurar o ecra principal");
         enabled = event.isStencilEnabled();
      }

      return enabled;
   }

   public static void texture(int width, int height) {
      GlStateManager._texImage2D(
         GL32.GL_TEXTURE_2D, 0, GL32.GL_DEPTH32F_STENCIL8, width, height, 0, GL32.GL_DEPTH_STENCIL, GL32.GL_FLOAT_32_UNSIGNED_INT_24_8_REV, null
      );
   }
}
