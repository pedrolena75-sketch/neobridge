package net.neoforged.neoforge.client.model;

import com.google.common.collect.ImmutableList;
import com.google.common.collect.ImmutableMap;
import dev.neobridge.compat.client.ModelExt;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.jetbrains.annotations.Nullable;

/**
 * Um modelo feito de varios modelos por baixo, cada um com o seu nome.
 *
 * <p>O que os mods usam a serio e o Baked: a CodeChickenLib constroi um destes para os modelos de itens dela. Os
 * pedacos sao perguntados um a um, cada um so pelas faces da camada que esta a ser desenhada, como no NeoForge. O que
 * fica de fora e dar a cada pedaco os seus proprios dados de modelo, porque o NeoBridge nao segue esses dados de todo:
 * cada pedaco recebe os do conjunto.
 */
public class CompositeModel {
   public static class Baked implements IDynamicBakedModel {
      private final boolean isAmbientOcclusion;
      private final boolean isGui3d;
      private final boolean isSideLit;
      private final TextureAtlasSprite particle;
      private final ItemOverrides overrides;
      private final ItemTransforms transforms;
      private final ImmutableMap<String, BakedModel> children;
      private final ImmutableList<BakedModel> itemPasses;

      public Baked(boolean isGui3d, boolean isSideLit, boolean isAmbientOcclusion, TextureAtlasSprite particle, ItemTransforms transforms, ItemOverrides overrides, ImmutableMap<String, BakedModel> children, ImmutableList<BakedModel> itemPasses) {
         this.children = children;
         this.isAmbientOcclusion = isAmbientOcclusion;
         this.isGui3d = isGui3d;
         this.isSideLit = isSideLit;
         this.particle = particle;
         this.overrides = overrides;
         this.transforms = transforms;
         this.itemPasses = itemPasses;
      }

      public List<BakedQuad> getQuads(@Nullable BlockState state, @Nullable Direction side, RandomSource rand, ModelData data, @Nullable RenderType renderType) {
         List<BakedQuad> todas = new ArrayList<>();
         for (Map.Entry<String, BakedModel> entry : this.children.entrySet()) {
            BakedModel child = entry.getValue();
            if (accepts(child, state, rand, renderType)) {
               todas.addAll(ModelExt.getQuads(child, state, side, rand, data, renderType));
            }
         }

         return todas;
      }

      /**
       * Num bloco cada pedaco so da quads na camada que declara: sem isto o conjunto inteiro desenhava-se outra vez em
       * cada camada que o bloco pede (z-fighting, e o translucido a escurecer duas vezes). Em itens o render type vem
       * nulo e junta-se tudo, como no NeoForge. Um pedaco que nao declara camadas entra sempre, que e o que o NeoForge
       * faz com um modelo vanilla.
       */
      private static boolean accepts(BakedModel child, @Nullable BlockState state, RandomSource rand, @Nullable RenderType renderType) {
         if (renderType == null || state == null) {
            return true;
         }

         ChunkRenderTypeSet types = ModelExt.declaredRenderTypes(child, state, rand);
         return types == null || types.contains(renderType);
      }

      /**
       * A uniao das camadas dos pedacos, para o bloco ficar em todas as que precisa (ver ModelRenderTypes). Vazia quando
       * nenhum pedaco declara nada: ai o ModelExt deixa o bloco como esta, senao o filtro acima nao deixava passar nada.
       */
      public ChunkRenderTypeSet getRenderTypes(BlockState state, RandomSource rand, ModelData data) {
         List<ChunkRenderTypeSet> sets = new ArrayList<>();
         for (BakedModel child : this.children.values()) {
            ChunkRenderTypeSet types = ModelExt.declaredRenderTypes(child, state, rand);
            if (types != null) {
               sets.add(types);
            }
         }

         return sets.isEmpty() ? ChunkRenderTypeSet.none() : ChunkRenderTypeSet.union(sets);
      }

      @Override
      public boolean useAmbientOcclusion() {
         return this.isAmbientOcclusion;
      }

      @Override
      public boolean isGui3d() {
         return this.isGui3d;
      }

      @Override
      public boolean usesBlockLight() {
         return this.isSideLit;
      }

      @Override
      public boolean isCustomRenderer() {
         return false;
      }

      @Override
      public TextureAtlasSprite getParticleIcon() {
         return this.particle;
      }

      @Override
      public ItemOverrides getOverrides() {
         return this.overrides;
      }

      @Override
      public ItemTransforms getTransforms() {
         return this.transforms;
      }

      public List<BakedModel> getRenderPasses(ItemStack itemStack, boolean fabulous) {
         return this.itemPasses;
      }

      @Nullable
      public BakedModel getPart(String name) {
         return this.children.get(name);
      }
   }
}
