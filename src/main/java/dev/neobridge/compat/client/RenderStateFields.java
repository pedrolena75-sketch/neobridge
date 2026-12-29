package dev.neobridge.compat.client;

import net.minecraft.core.Holder;
import net.minecraft.world.level.saveddata.maps.MapDecorationType;

/** Os campos que o NeoForge acrescenta aos estados de desenho do jogo. */
public final class RenderStateFields {
   private RenderStateFields() {
   }

   public interface Bob {
      boolean neobridge$bob();

      void neobridge$bob(boolean bob);
   }

   public interface Spread {
      boolean neobridge$spread();

      void neobridge$spread(boolean spread);
   }

   public interface Decoration {
      Holder<MapDecorationType> neobridge$type();

      void neobridge$type(Holder<MapDecorationType> type);
   }
}
