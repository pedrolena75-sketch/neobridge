package net.neoforged.neoforgespi.locating;

/** De onde veio o ficheiro do mod: o jar que o traz dentro, ou null se estava na pasta de mods. */
public record ModFileDiscoveryAttributes(IModFile parent) {
   public static final ModFileDiscoveryAttributes DEFAULT = new ModFileDiscoveryAttributes(null);

   public ModFileDiscoveryAttributes withParent(IModFile parent) {
      return new ModFileDiscoveryAttributes(parent);
   }
}
