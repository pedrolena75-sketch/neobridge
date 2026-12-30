package dev.neobridge.ext;

import net.minecraft.client.particle.ParticleRenderType;

/** O NeoForge desenha as particulas opacas antes da agua, senao desaparecem por tras dela (MC-161917). */
public final class ParticlePhase {
   /** TRUE: so as opacas; FALSE: so as outras; null: todas de uma vez (graficos Fabulous). */
   public static Boolean solid;

   private ParticlePhase() {
   }

   // shortcut: um tipo de um mod marcado como opaco sai com as translucidas, como na vanilla, ate aparecer um que se note
   public static boolean skips(Object type) {
      return solid != null && solid != (type == ParticleRenderType.PARTICLE_SHEET_OPAQUE);
   }
}
