package dev.neobridge.client;

import dev.neobridge.compat.client.ModelExt;
import dev.neobridge.compat.client.ModelParts;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;
import net.fabricmc.fabric.api.blockview.v2.FabricBlockView;
import net.fabricmc.fabric.api.renderer.v1.Renderer;
import net.fabricmc.fabric.api.renderer.v1.material.BlendMode;
import net.fabricmc.fabric.api.renderer.v1.material.RenderMaterial;
import net.fabricmc.fabric.api.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.util.TriState;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.DelegateBakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;

/**
 * Modelos de mods NeoForge que mudam com o ModelData do bloco ou se desenham em varias camadas (cabos, blocos
 * disfarcados, armarios). O NeoForge muda o SectionCompiler para lhes passar tudo isso; aqui entram pela API de desenho
 * da Fabric, que o Indigo e o Sodium ja respeitam: o ModelData chega pela copia dos dados do block entity que a Fabric
 * API tira no fio principal (ver BlockEntityRenderDataMixin).
 */
public final class DynamicModels {
   private static final Direction[] SIDES = {Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.WEST, Direction.EAST, null};
   private static final RenderMaterial[][] MATERIALS = new RenderMaterial[BlendMode.values().length][TriState.values().length];

   private DynamicModels() {
   }

   /** Sem um desenhador da Fabric API (um mod de desempenho que o tire) fica o caminho do jogo. */
   private static final boolean RENDERER = hasRenderer();

   private static boolean hasRenderer() {
      try {
         return Renderer.get() != null;
      } catch (RuntimeException e) {
         return false;
      }
   }

   public static boolean is(BakedModel model) {
      return RENDERER && (ModelExt.isDynamic(model) || model instanceof ModelParts.Baked simple && !simple.neobridge$renderTypes().isEmpty());
   }

   public static void emit(
      BakedModel model, QuadEmitter emitter, BlockAndTintGetter view, BlockState state, BlockPos pos, Supplier<RandomSource> random, Predicate<Direction> cullTest
   ) {
      ModelData data = ModelExt.getModelData(model, view, pos, state, dataAt(view, pos));
      for (RenderType type : ModelExt.getRenderTypes(model, state, random.get(), data)) {
         BlendMode blend = BlendMode.fromRenderLayer(type);
         TriState ao = switch (ModelExt.useAmbientOcclusion(model, state, data, type)) {
            case TRUE -> TriState.TRUE;
            case DEFAULT -> TriState.DEFAULT;
            case FALSE -> TriState.FALSE;
         };
         for (Direction side : SIDES) {
            if (side == null || !cullTest.test(side)) {
               for (BakedQuad quad : ModelExt.getQuads(model, state, side, random.get(), data, type)) {
                  emitter.fromVanilla(quad, material(blend, ModelExt.hasAmbientOcclusion(quad) ? ao : TriState.FALSE), side).emit();
               }
            }
         }
      }
   }

   private static ModelData dataAt(BlockAndTintGetter view, BlockPos pos) {
      return ((FabricBlockView)view).getBlockEntityRenderData(pos) instanceof ModelData data ? data : ModelData.EMPTY;
   }

   private static RenderMaterial material(BlendMode blend, TriState ao) {
      RenderMaterial material = MATERIALS[blend.ordinal()][ao.ordinal()];
      if (material == null) {
         material = Renderer.get().materialFinder().blendMode(blend).ambientOcclusion(ao).find();
         MATERIALS[blend.ordinal()][ao.ordinal()] = material;
      }

      return material;
   }

   /** O modelo preso a um ModelData e a uma camada, para o dar aos metodos do jogo que nao os sabem receber. */
   public static BakedModel with(BakedModel model, ModelData data, RenderType type) {
      return new Bound(model, data == null ? ModelData.EMPTY : data, type);
   }

   private static final class Bound extends DelegateBakedModel {
      private final ModelData data;
      private final RenderType type;

      private Bound(BakedModel model, ModelData data, RenderType type) {
         super(model);
         this.data = data;
         this.type = type;
      }

      @Override
      public List<BakedQuad> getQuads(BlockState state, Direction side, RandomSource random) {
         return ModelExt.getQuads(this.parent, state, side, random, this.data, this.type);
      }

      @Override
      public boolean isVanillaAdapter() {
         return true; // os quads ja vem deste getQuads
      }
   }
}
