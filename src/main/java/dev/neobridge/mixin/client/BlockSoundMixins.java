package dev.neobridge.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import dev.neobridge.ext.BlockAnswers;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** getSoundType com o sitio, ao bater num bloco e ao parti-lo. */
public final class BlockSoundMixins {
   private static final String SOUND = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;";

   private BlockSoundMixins() {
   }

   @Mixin(MultiPlayerGameMode.class)
   public abstract static class Hit {
      @WrapOperation(method = "continueDestroyBlock", at = @At(value = "INVOKE", target = SOUND))
      private SoundType neobridge$sound(BlockState state, Operation<SoundType> original, @Local(argsOnly = true) BlockPos pos) {
         Minecraft minecraft = Minecraft.getInstance();
         return BlockAnswers.sound(state, minecraft.level, pos, minecraft.player, original);
      }
   }

   @Mixin(LevelRenderer.class)
   public abstract static class Broken {
      @WrapOperation(method = "levelEvent", at = @At(value = "INVOKE", target = SOUND))
      private SoundType neobridge$sound(BlockState state, Operation<SoundType> original, @Local(argsOnly = true) BlockPos pos) {
         return BlockAnswers.sound(state, Minecraft.getInstance().level, pos, null, original);
      }
   }
}
