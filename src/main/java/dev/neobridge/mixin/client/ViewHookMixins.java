package dev.neobridge.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Camera;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.options.controls.KeyBindsList;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.client.extensions.IKeyMappingExtension;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** O jogador visto por outra camara e o ecra das teclas. */
public final class ViewHookMixins {
   private ViewHookMixins() {
   }
   /** Com a camara noutra entidade (cameras de vigilancia, drones), o jogador ve-se a si proprio. */
   @Mixin(LevelRenderer.class)
   public abstract static class Self {
      @Shadow
      @Final
      private Minecraft minecraft;

      @WrapOperation(method = "collectVisibleEntities", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Camera;getEntity()Lnet/minecraft/world/entity/Entity;", ordinal = 3))
      private Entity neobridge$self(Camera camera, Operation<Entity> original, @Local Entity entity) {
         return entity == this.minecraft.player && !this.minecraft.player.isSpectator() ? entity : original.call(camera);
      }
   }

   /** O ecra das teclas avisa do conflito tambem com a tecla modificadora (SHIFT contra SHIFT+G). */
   @Mixin(KeyBindsList.KeyEntry.class)
   public abstract static class Keys {
      @WrapOperation(method = "refreshEntry", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/KeyMapping;same(Lnet/minecraft/client/KeyMapping;)Z"))
      private boolean neobridge$conflict(KeyMapping key, KeyMapping other, Operation<Boolean> original) {
         return original.call(key, other) || ((IKeyMappingExtension)other).hasKeyModifierConflict(key);
      }
   }
}
