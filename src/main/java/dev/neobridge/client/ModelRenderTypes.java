package dev.neobridge.client;

import dev.neobridge.NeoBridge;
import dev.neobridge.NeoModManager;
import dev.neobridge.compat.client.ModelExt;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ChunkRenderTypeSet;
import org.jetbrains.annotations.Nullable;

/**
 * A camada (solida, recortada, translucida) dos blocos dos mods NeoForge. No NeoForge cada modelo diz a sua: pelo
 * "render_type" do JSON, ou pelo getRenderTypes de um modelo feito em codigo (o vidro de quartzo do AE2). Os mods ja nao
 * chamam ItemBlockRenderTypes.setRenderLayer, e no Fabric a camada e por bloco (BlockRenderLayerMap): sem isto esses
 * blocos (os rebentos de quartzo do AE2, o dreadlamp do Torchmaster, pecas do Create) ficavam na camada solida, com o
 * fundo transparente das texturas a preto.
 */
public final class ModelRenderTypes {
   /** Com modelos de varias camadas o bloco fica na mais permissiva: a translucida tambem desenha o que e recortado. */
   private static final List<String> ORDER = List.of("solid", "cutout_mipped", "cutout_mipped_all", "cutout", "tripwire", "translucent");
   private static volatile Map<Block, Integer> fromJson = Map.of();

   private ModelRenderTypes() {
   }

   /** No fim do carregamento dos modelos (num fio de trabalho): o "render_type" dos modelos de cada bloco NeoForge. */
   public static void collect(Map<ModelResourceLocation, UnbakedModel> topLevel, Map<ResourceLocation, UnbakedModel> models) {
      if (!NeoModManager.hasMods()) {
         return;
      }

      Map<Block, Integer> found = new HashMap<>();
      topLevel.forEach((location, unbaked) -> {
         // so os estados de blocos ("" ou "facing=north,..."); "inventory" sao itens e os outros, modelos avulsos
         String variant = location.variant();
         if ((variant.isEmpty() || variant.contains("=")) && NeoModManager.isNeoForgeMod(location.id().getNamespace())) {
            BuiltInRegistries.BLOCK.getOptional(location.id()).ifPresent(block -> {
               int best = 0;
               for (ResourceLocation dependency : unbaked.getDependencies()) {
                  best = Math.max(best, rank(models.get(dependency)));
               }

               if (best > 0) {
                  found.merge(block, best, Math::max);
               }
            });
         }
      });
      fromJson = found;
   }

   /**
    * No fio principal, com os modelos cozidos e antes de os chunks se refazerem. So muda os blocos que continuam na
    * camada solida: os que o mod (ou outro mod) pos noutra ficam como estao.
    */
   public static void apply(Map<ModelResourceLocation, BakedModel> baked) {
      Map<Block, Integer> json = fromJson;
      fromJson = Map.of();
      if (!NeoModManager.hasMods()) {
         return;
      }

      RandomSource random = RandomSource.create(42L);
      int changed = 0;
      for (Map.Entry<net.minecraft.resources.ResourceKey<Block>, Block> entry : BuiltInRegistries.BLOCK.entrySet()) {
         Block block = entry.getValue();
         if (!NeoModManager.isNeoForgeMod(entry.getKey().location().getNamespace())
            || ItemBlockRenderTypes.getChunkRenderType(block.defaultBlockState()) != RenderType.solid()) {
            continue;
         }

         int best = json.getOrDefault(block, 0);
         for (BlockState state : block.getStateDefinition().getPossibleStates()) {
            BakedModel model = baked.get(BlockModelShaper.stateToModelLocation(state));
            if (model != null && best < ORDER.size() - 1) {
               best = Math.max(best, declared(model, state, random));
            }
         }

         if (best > 0) {
            BlockRenderLayerMap.INSTANCE.putBlock(block, layer(best));
            changed++;
         }
      }

      if (changed > 0) {
         NeoBridge.LOG.info("{} bloco(s) de mods NeoForge ficam na camada que os seus modelos pedem (recortada ou translucida)", changed);
      }
   }

   /** A camada mais permissiva que o modelo declara pelo getRenderTypes do NeoForge (0 se nao declara). */
   private static int declared(BakedModel model, BlockState state, RandomSource random) {
      try {
         ChunkRenderTypeSet types = ModelExt.declaredRenderTypes(model, state, random);
         int best = 0;
         if (types != null) {
            for (RenderType type : types) {
               best = Math.max(best, rank(type));
            }
         }

         return best;
      } catch (Throwable t) {
         NeoBridge.LOG.debug("getRenderTypes de {} falhou", model.getClass().getName(), t);
         return 0;
      }
   }

   private static int rank(@Nullable UnbakedModel unbaked) {
      if (!(unbaked instanceof BlockModel model)) {
         return 0;
      }

      int best = rank(GeometryLoaders.renderType(model));
      BlockModel owner = GeometryLoaders.withGeometry(model);
      if (owner != null && ((GeometryLoaders.Holder)owner).neobridge$ownGeometry() instanceof CompositeGeometry composite) {
         for (BlockModel child : composite.children()) {
            best = Math.max(best, rank(child));
         }
      }

      return best;
   }

   private static int rank(@Nullable ResourceLocation type) {
      if (type == null || type.getNamespace().equals(ResourceLocation.DEFAULT_NAMESPACE)) {
         return type == null ? 0 : Math.max(0, ORDER.indexOf(type.getPath()));
      }

      net.neoforged.neoforge.client.RenderTypeGroup own = net.neoforged.neoforge.client.NamedRenderTypeManager.NEOBRIDGE$NAMED.get(type);
      return own == null || own.isEmpty() ? 0 : rank(own.block());
   }

   private static int rank(RenderType type) {
      if (type == RenderType.translucent()) {
         return ORDER.indexOf("translucent");
      } else if (type == RenderType.tripwire()) {
         return ORDER.indexOf("tripwire");
      } else if (type == RenderType.cutout()) {
         return ORDER.indexOf("cutout");
      } else {
         return type == RenderType.cutoutMipped() ? ORDER.indexOf("cutout_mipped") : 0;
      }
   }

   private static RenderType layer(int rank) {
      return switch (ORDER.get(rank)) {
         case "cutout_mipped", "cutout_mipped_all" -> RenderType.cutoutMipped();
         case "cutout" -> RenderType.cutout();
         case "tripwire" -> RenderType.tripwire();
         case "translucent" -> RenderType.translucent();
         default -> RenderType.solid();
      };
   }
}
