package cpw.mods.jarhandling;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Optional;

/**
 * Ponte do NeoBridge para o jar de um mod visto pelo SecureJarHandler do NeoForge: so a parte que os mods usam para
 * achar os seus ficheiros (o Puzzles Lib faz com isto a lista de mods). As assinaturas dos jars nao existem no Fabric.
 */
public interface SecureJar {
   Path getPrimaryPath();

   Path getRootPath();

   String name();

   default Path getPath(String first, String... rest) {
      Path path = this.getRootPath().resolve(first);
      for (String part : rest) {
         path = path.resolve(part);
      }

      return path;
   }

   default boolean hasSecurityData() {
      return false;
   }

   default ModuleDataProvider moduleDataProvider() {
      return new ModuleDataProvider() {
         @Override
         public String name() {
            return SecureJar.this.name();
         }

         @Override
         public URI uri() {
            return SecureJar.this.getPrimaryPath().toUri();
         }

         @Override
         public Optional<URI> findFile(String name) {
            return Optional.of(SecureJar.this.getPath(name)).filter(Files::exists).map(Path::toUri);
         }

         @Override
         public Optional<InputStream> open(String name) {
            return Optional.of(SecureJar.this.getPath(name)).filter(Files::exists).map(path -> {
               try {
                  return Files.newInputStream(path);
               } catch (IOException e) {
                  throw new UncheckedIOException(e);
               }
            });
         }
      };
   }

   interface ModuleDataProvider {
      String name();

      URI uri();

      Optional<URI> findFile(String name);

      Optional<InputStream> open(String name);
   }
}
