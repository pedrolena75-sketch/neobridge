package dev.neobridge.mixin.client;

import dev.neobridge.compat.RichLanguage;
import java.util.List;
import java.util.Map;
import net.minecraft.client.resources.language.ClientLanguage;
import net.minecraft.server.packs.resources.ResourceManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Guarda no idioma os componentes lidos dos ficheiros (ver {@link RichLanguage}). */
@Mixin(ClientLanguage.class)
public abstract class ClientLanguageMixin {
   @Shadow
   @Final
   private Map<String, String> storage;

   @Inject(method = "loadFrom", at = @At("HEAD"))
   private static void neobridge$start(ResourceManager manager, List<String> languages, boolean rightToLeft, CallbackInfoReturnable<ClientLanguage> cir) {
      RichLanguage.LOADING.get().clear();
   }

   @Inject(method = "loadFrom", at = @At("RETURN"))
   private static void neobridge$components(ResourceManager manager, List<String> languages, boolean rightToLeft, CallbackInfoReturnable<ClientLanguage> cir) {
      ((RichLanguage)cir.getReturnValue()).neobridge$components(Map.copyOf(RichLanguage.LOADING.get()));
   }

   public Map<String, String> getLanguageData() {
      return this.storage;
   }
}
