package net.neoforged.fml;

import org.apache.logging.log4j.Marker;
import org.apache.logging.log4j.MarkerManager;

/** Ponte: os marcadores de log do FML. */
public final class Logging {
   public static final Marker CORE = MarkerManager.getMarker("CORE");
   public static final Marker LOADING = MarkerManager.getMarker("LOADING");
   public static final Marker SCAN = MarkerManager.getMarker("SCAN");
   public static final Marker SPLASH = MarkerManager.getMarker("SPLASH");

   private Logging() {}
}
