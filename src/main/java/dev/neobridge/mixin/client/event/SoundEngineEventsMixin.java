package dev.neobridge.mixin.client.event;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.neobridge.NeoModManager;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.SoundEngine;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.event.sound.SoundEngineLoadEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SoundEngine.class)
public abstract class SoundEngineEventsMixin {
   @WrapMethod(method = "play")
   private void neobridge$play(SoundInstance sound, Operation<Void> original) {
      SoundInstance result = ClientHooks.playSound((SoundEngine)(Object)this, sound);
      if (result != null) {
         original.call(result);
      }
   }

   @Inject(method = "loadLibrary", at = @At("TAIL"))
   private void neobridge$loaded(CallbackInfo ci) {
      SoundEngine engine = (SoundEngine)(Object)this;
      NeoModManager.postToAll(c -> new SoundEngineLoadEvent(engine), "carregar motor de som");
   }
}
