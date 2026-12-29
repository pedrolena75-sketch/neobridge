package dev.neobridge.mixin.ext;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.block.state.properties.RailShape;
import net.neoforged.neoforge.common.extensions.IBaseRailBlockExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;

/** shortcut: os carrinhos e o RailState do jogo leem a propriedade do bloco, nao estes metodos; ligar quando um mod os redefinir. */
@Mixin(BaseRailBlock.class)
public abstract class BaseRailBlockExtensionMixin implements IBaseRailBlockExtension {
   @Shadow
   public abstract boolean isStraight();

   @Shadow
   public abstract Property<RailShape> getShapeProperty();

   @Override
   public boolean isFlexibleRail(BlockState state, BlockGetter level, BlockPos pos) {
      return !this.isStraight();
   }

   @Override
   public RailShape getRailDirection(BlockState state, BlockGetter level, BlockPos pos, AbstractMinecart cart) {
      return state.getValue(this.getShapeProperty());
   }
}
