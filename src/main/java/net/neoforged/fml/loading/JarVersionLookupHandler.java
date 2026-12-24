package net.neoforged.fml.loading;

import java.util.Optional;

/** Ponte: o FML le aqui a versao do MANIFEST do jar. Usa o proprio Package do Java, que da o mesmo. */
public final class JarVersionLookupHandler {
   private JarVersionLookupHandler() {}

   public static Optional<String> getVersion(Class<?> clazz) {
      Package pkg = clazz == null ? null : clazz.getPackage();
      return Optional.ofNullable(pkg == null ? null : pkg.getImplementationVersion());
   }

   public static Optional<String> getImplementationTitle(Class<?> clazz) {
      Package pkg = clazz == null ? null : clazz.getPackage();
      return Optional.ofNullable(pkg == null ? null : pkg.getImplementationTitle());
   }
}
