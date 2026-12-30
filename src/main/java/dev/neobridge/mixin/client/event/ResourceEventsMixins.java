package dev.neobridge.mixin.client.event;

import net.minecraft.client.renderer.texture.SpriteLoader;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.neoforged.fml.ModLoader;
import net.neoforged.neoforge.client.event.TextureAtlasStitchedEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TextureAtlas.class)
public abstract class ResourceEventsMixins {
   @Inject(method = "upload", at = @At("TAIL"))
   private void neobridge$stitched(SpriteLoader.Preparations preparations, CallbackInfo ci) {
      ModLoader.postEvent(new TextureAtlasStitchedEvent((TextureAtlas)(Object)this));
      ModLoader.postEvent(new net.neoforged.neoforge.client.event.TextureStitchEvent.Post((TextureAtlas)(Object)this));
   }
}
