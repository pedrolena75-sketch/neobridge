package dev.neobridge.mixin;

import dev.neobridge.bridge.ConditionalJson;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Antes de cada listener usar os seus JSONs: aqui as tags ja estao lidas (ver {@link ConditionalJson}). */
@Mixin(SimplePreparableReloadListener.class)
public abstract class ConditionalApplyMixin {
   @Inject(method = "method_18790", at = @At("HEAD"))
   private void neobridge$conditions(ResourceManager manager, ProfilerFiller profiler, Object prepared, CallbackInfo ci) {
      if ((Object)this instanceof SimpleJsonResourceReloadListener) {
         ConditionalJson.apply(prepared);
      }
   }
}
