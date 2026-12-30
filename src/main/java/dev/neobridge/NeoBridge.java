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

   /** Aqui e nao no NeoModManager: um aviso dado enquanto os mixins se preparam nao pode carregar classes do jogo. */
   public static String modIdOf(Class<?> cls) {
      if (cls == null) {
         return null;
      }

      try {
         java.security.CodeSource source = cls.getProtectionDomain().getCodeSource();
         if (source == null || source.getLocation() == null) {
            return null;
         }

         // os jars traduzidos tem nomes unicos (nome-hash.jar): basta comparar o nome
         String file = java.nio.file.Path.of(source.getLocation().toURI()).getFileName().toString();
         for (LoadedJar jar : jars()) {
            if (jar.runtimeJar().getFileName().toString().equals(file)) {
               return jar.scanned().mods().isEmpty()
                  ? jar.scanned().source().getFileName().toString().replaceAll("\\.jar$", "")
                  : jar.scanned().mods().get(0).modId();
            }
         }
      } catch (java.net.URISyntaxException | RuntimeException | LinkageError e) {
         // CodeSource ilegivel: fica por saber
      }

      return null;
   }
}
