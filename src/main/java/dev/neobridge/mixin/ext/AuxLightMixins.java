package dev.neobridge.mixin.ext;

import dev.neobridge.ext.BehaviourOverrides;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.common.extensions.IBlockGetterExtension;
import net.neoforged.neoforge.common.extensions.IBlockStateExtension;
import net.neoforged.neoforge.common.world.AuxiliaryLightManager;
import net.neoforged.neoforge.common.world.LevelChunkAuxiliaryLightManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/** Blocos que dao luz conforme o que tem dentro: o valor fica guardado no chunk, onde a luz o pode ler de outro fio. */
public final class AuxLightMixins {
   private AuxLightMixins() {
   }

   @Mixin(LevelChunk.class)
   public abstract static class Chunk implements IBlockGetterExtension {
      @Unique
      private final LevelChunkAuxiliaryLightManager neobridge$auxLight = new LevelChunkAuxiliaryLightManager((LevelChunk)(Object)this);

      @Override
      public AuxiliaryLightManager getAuxLightManager(ChunkPos pos) {
         return this.neobridge$auxLight;
      }

      @WrapOperation(
         method = {"setBlockEntity", "removeBlockEntity"},
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/entity/BlockEntity;setRemoved()V")
      )
      private void neobridge$dark(BlockEntity blockEntity, Operation<Void> original) {
         original.call(blockEntity);
         this.neobridge$auxLight.removeLightAt(blockEntity.getBlockPos());
      }
   }

   @Mixin(BlockGetter.class)
   public interface Emission {
      @ModifyReturnValue(method = "getLightEmission", at = @At("RETURN"))
      private int neobridge$emission(int light, @Local(argsOnly = true) BlockPos pos) {
         BlockGetter self = (BlockGetter)this;
         return BehaviourOverrides.LIGHT.in(self.getBlockState(pos).getBlock())
            ? ((IBlockStateExtension)self.getBlockState(pos)).getLightEmission(self, pos)
            : light;
      }
   }
}
