package dev.neobridge;

import dev.neobridge.loader.LoadedJar;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class NeoBridge {
   public static final String MOD_ID = "neobridge";
   public static final String MODS_FOLDER = "neoforge-mods";
   public static final Logger LOG = LoggerFactory.getLogger("NeoBridge");
   private static final List<LoadedJar> JARS = new ArrayList<>();

   private NeoBridge() {
   }

   public static void addJar(LoadedJar jar) {
      JARS.add(jar);
   }

   public static List<LoadedJar> jars() {
      return Collections.unmodifiableList(JARS);
   }
}
