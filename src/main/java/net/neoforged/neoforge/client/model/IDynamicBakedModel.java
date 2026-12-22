package net.neoforged.neoforge.client.model;

import java.util.List;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * Modelo que gera quads a partir de ModelData. O caminho vanilla (sem ModelData) delega para a versao estendida
 * com ModelData.EMPTY, que e como o NeoForge se comporta fora do renderizador de chunks.
 */
public interface IDynamicBakedModel extends BakedModel {
   @Override
   default List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource rand) {
      return this.getQuads(state, side, rand, ModelData.EMPTY, null);
   }

   List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource rand, ModelData data, RenderType renderType);
}
