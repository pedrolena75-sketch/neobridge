package dev.neobridge.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.neobridge.NeoModManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Um bloco de um mod NeoForge desativado (posto por /setblock ou guardado no mundo de quando o mod funcionava) fica sem
 * BlockEntity em vez de crashar o jogo: o tipo dele pode nem estar registado (Better Pipes sem o ARLib) ou a classe nao
 * carregar. Erros de blocos de mods ativos passam como antes.
 */
@Mixin(LevelChunk.class)
abstract class DisabledBlockEntityMixin {
   @WrapOperation(
      method = {"setBlockState", "createBlockEntity"},
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/block/EntityBlock;newBlockEntity(Lnet/minecraft/core/BlockPos;Lnet/minecraft/world/level/block/state/BlockState;)Lnet/minecraft/world/level/block/entity/BlockEntity;"
      )
   )
   private BlockEntity neobridge$disabledBlockEntity(EntityBlock block, BlockPos pos, BlockState state, Operation<BlockEntity> original) {
      try {
         return original.call(block, pos, state);
      } catch (LinkageError | RuntimeException e) {
         if (NeoModManager.anyDisabled() && NeoModManager.isDisabledBlock(state.getBlock(), e)) {
            return null;
         }

         throw e;
      }
   }
}
