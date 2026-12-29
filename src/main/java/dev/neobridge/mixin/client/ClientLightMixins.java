package dev.neobridge.mixin.client;

import dev.neobridge.ext.BehaviourOverrides;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.chunk.RenderChunkRegion;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.extensions.IBlockGetterExtension;
import net.neoforged.neoforge.common.extensions.IBlockStateExtension;
import net.neoforged.neoforge.common.world.AuxiliaryLightManager;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/** A luz que depende do que o bloco tem dentro, do lado do desenho. */
public final class ClientLightMixins {
   private ClientLightMixins() {
   }

   @Mixin(RenderChunkRegion.class)
   public abstract static class Region implements IBlockGetterExtension {
      @Shadow
      @Final
      protected Level level;

      @Override
      public AuxiliaryLightManager getAuxLightManager(ChunkPos pos) {
         return ((IBlockGetterExtension)this.level).getAuxLightManager(pos);
      }
   }

   @Mixin(LevelRenderer.class)
   public abstract static class Color {
      @WrapOperation(
         method = "getLightColor(Lnet/minecraft/world/level/BlockAndTintGetter;Lnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)I",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getLightEmission()I")
      )
      private static int neobridge$emission(BlockState state, Operation<Integer> original, @Local(argsOnly = true) BlockAndTintGetter level, @Local(argsOnly = true) BlockPos pos) {
         return BehaviourOverrides.LIGHT.in(state.getBlock()) ? ((IBlockStateExtension)state).getLightEmission(level, pos) : original.call(state);
      }
   }
}
