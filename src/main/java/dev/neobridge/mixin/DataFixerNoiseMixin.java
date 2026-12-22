package dev.neobridge.mixin;

import net.minecraft.Util;
import org.slf4j.Logger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

// "No data fixer registered for contraption": o datafixer vanilla so conhece entidades vanilla, por isso cada entidade
// de mod (Create, AE2, mods Fabric) gerava um ERROR falso no log. Passa a debug; nada muda no funcionamento.
@Mixin(Util.class)
public abstract class DataFixerNoiseMixin {
   @Redirect(
      method = "doFetchChoiceType",
      at = @At(value = "INVOKE", target = "Lorg/slf4j/Logger;error(Ljava/lang/String;Ljava/lang/Object;)V", remap = false),
      require = 0
   )
   private static void neobridge$quietModdedTypes(Logger logger, String message, Object key) {
      logger.debug(message, key);
   }
}
