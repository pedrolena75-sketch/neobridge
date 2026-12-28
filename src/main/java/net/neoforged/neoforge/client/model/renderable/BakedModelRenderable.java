package net.neoforged.neoforge.client.model.renderable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.Arrays;
import java.util.stream.Stream;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Unit;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Vector4f;

/** Desenha um modelo ja cozido fora do mundo, por exemplo no desenho de um bloco com entidade. */
public class BakedModelRenderable implements IRenderable<BakedModelRenderable.Context> {
   private final BakedModel model;

   private BakedModelRenderable(BakedModel model) {
      this.model = model;
   }

   public static BakedModelRenderable of(ModelResourceLocation model) {
      return of(Minecraft.getInstance().getModelManager().getModel(model));
   }

   public static BakedModelRenderable of(BakedModel model) {
      return new BakedModelRenderable(model);
   }

   @Override
   public void render(
      PoseStack poseStack, MultiBufferSource bufferSource, ITextureRenderTypeLookup lookup, int light, int overlay, float partialTick, BakedModelRenderable.Context context
   ) {
      VertexConsumer buffer = bufferSource.getBuffer(lookup.get(InventoryMenu.BLOCK_ATLAS));
      Vector4f tint = context.tint();
      for (Direction direction : context.faces()) {
         context.randomSource().setSeed(context.seed());
         for (BakedQuad quad : this.model.getQuads(context.state(), direction, context.randomSource())) {
            buffer.putBulkData(poseStack.last(), quad, tint.x(), tint.y(), tint.z(), tint.w(), light, overlay);
         }
      }
   }

   public IRenderable<Unit> withContext(ModelData modelData) {
      return this.withContext(new BakedModelRenderable.Context(modelData));
   }

   public IRenderable<ModelData> withModelDataContext() {
      return (poseStack, bufferSource, lookup, light, overlay, partialTick, data) -> this.render(
         poseStack, bufferSource, lookup, light, overlay, partialTick, new BakedModelRenderable.Context(data)
      );
   }

   public record Context(BlockState state, Direction[] faces, RandomSource randomSource, long seed, ModelData data, Vector4f tint) {
      private static final Direction[] ALL_FACES_AND_NULL = Stream.concat(Arrays.stream(Direction.values()), Stream.of((Direction)null)).toArray(Direction[]::new);
      private static final Vector4f WHITE = new Vector4f(1.0F, 1.0F, 1.0F, 1.0F);

      public Context(ModelData data) {
         this(null, ALL_FACES_AND_NULL, RandomSource.create(), 42L, data, WHITE);
      }
   }
}
