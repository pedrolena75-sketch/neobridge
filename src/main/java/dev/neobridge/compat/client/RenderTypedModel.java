package dev.neobridge.compat.client;

import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.DelegateBakedModel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.RenderTypeGroup;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * No NeoForge o SimpleBakedModel guarda a camada em que se desenha; o da vanilla nao tem onde. Este embrulho diz qual
 * e pelo getRenderTypes, que e por onde o ModelExt e o ModelRenderTypes ja perguntam.
 */
public final class RenderTypedModel extends DelegateBakedModel {
   private final ChunkRenderTypeSet types;

   private RenderTypedModel(BakedModel parent, ChunkRenderTypeSet types) {
      super(parent);
      this.types = types;
   }

   public static BakedModel of(BakedModel model, RenderTypeGroup group) {
      if (group == null || group.isEmpty()) {
         return model;
      }

      if (model instanceof ModelParts.Baked simple) {
         simple.neobridge$setRenderTypes(group);
         return model;
      }

      return new RenderTypedModel(model, ChunkRenderTypeSet.of(group.block()));
   }

   /** Do IBakedModelExtension, que so chega ao BakedModel com o jogo a correr. */
   public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource random, ModelData data) {
      return this.types;
   }
}
