package cpw.mods.modlauncher;

import java.util.Optional;

/**
 * Ponte do NeoBridge para o Launcher do ModLauncher, o arranque do NeoForge. No Fabric o arranque e outro, por isso
 * nao ha plugins de lancamento para encontrar: devolve-se vazio em vez de fingir que ha.
 *
 * <p>Existe para o JUnitMain deles compilar. Nenhum caminho vivo do NeoBridge passa aqui.
 */
public final class Launcher {
   public static final Launcher INSTANCE = new Launcher();

   private final Environment environment = new Environment();

   private Launcher() {}

   public Environment environment() {
      return this.environment;
   }

   public static final class Environment {
      public Optional<Object> findLaunchPlugin(String name) {
         return Optional.empty();
      }
   }
}
