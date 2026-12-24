package net.neoforged.fml.common.asm.enumextension;

/** Ponte: o que o FML sabe sobre as entradas que os mods acrescentaram a um enum. */
public record ExtensionInfo(boolean extended, int vanillaCount, int totalCount) {
   public static ExtensionInfo nonExtended(Class<?> enumClass) {
      int n = enumClass.getEnumConstants() == null ? 0 : enumClass.getEnumConstants().length;
      return new ExtensionInfo(false, n, n);
   }
}
