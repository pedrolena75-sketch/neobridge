package dev.neobridge.ext;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import dev.neobridge.compat.Overrides;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.vehicle.AbstractMinecart;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.neoforge.common.extensions.IBaseRailBlockExtension;

/** O NeoForge pergunta a forma ao carril (getRailDirection), que pode responder conforme o sitio ou o carrinho; o jogo le-a do estado. */
public final class RailShapes {
   private RailShapes() {
   }

   public static Comparable<?> value(
      BlockState state, Property<?> property, Operation<Comparable<?>> original, BlockGetter level, BlockPos pos, AbstractMinecart cart
   ) {
      return state.getBlock() instanceof BaseRailBlock rail && property == rail.getShapeProperty() && Overrides.has(rail, "getRailDirection")
         ? ((IBaseRailBlockExtension)rail).getRailDirection(state, level, pos, cart)
         : original.call(state, property);
   }
}
