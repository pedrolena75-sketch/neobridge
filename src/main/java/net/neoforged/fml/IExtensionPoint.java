package net.neoforged.fml;

import java.util.function.BiPredicate;
import java.util.function.Supplier;

public interface IExtensionPoint {
   /**
    * No Forge decide se a lista de servidores mostra o visto ou a cruz por causa deste mod. Aqui essa marca nao existe:
    * guarda-se o que o mod disser, e nada mais.
    */
   record DisplayTest(Supplier<String> suppliedVersion, BiPredicate<String, Boolean> remoteVersionTest) implements IExtensionPoint {
      public static final String IGNORESERVERONLY = "IGNORESERVERONLY";
      public static final Supplier<DisplayTest> IGNORE_SERVER_VERSION = () -> new DisplayTest(IGNORESERVERONLY, (remote, server) -> true);
      public static final Supplier<DisplayTest> IGNORE_ALL_VERSION = () -> new DisplayTest("", (remote, server) -> true);

      public DisplayTest(String version, BiPredicate<String, Boolean> remoteVersionTest) {
         this(() -> version, remoteVersionTest);
      }
   }
}
