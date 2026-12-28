package net.neoforged.neoforgespi.locating;

import org.jetbrains.annotations.Nullable;

/** Como o ficheiro de um mod foi encontrado. Aqui so ha o mod que o traz dentro; leitores e localizadores nao existem no NeoBridge. */
public record ModFileDiscoveryAttributes(@Nullable IModFile parent) {
   public static final ModFileDiscoveryAttributes DEFAULT = new ModFileDiscoveryAttributes(null);

   public ModFileDiscoveryAttributes withParent(IModFile parent) {
      return new ModFileDiscoveryAttributes(parent);
   }
}
