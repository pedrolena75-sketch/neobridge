package dev.neobridge.mixin.ext;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.extensions.IBlockEntityExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(BlockEntity.class)
public abstract class BlockEntityExtensionMixin implements IBlockEntityExtension {
   @Shadow
   public abstract BlockEntityType<?> getType();

   /** No NeoForge conta o getType(): os letreiros e cabecas dos mods herdam do vanilla e so redefinem esse metodo. */
   @ModifyReturnValue(method = "isValidBlockState", at = @At("RETURN"))
   private boolean neobridge$validForType(boolean valid, BlockState state) {
      if (valid) {
         return true;
      }

      BlockEntityType<?> type = this.getType();
      return type != null && type.isValid(state);
   }
}
