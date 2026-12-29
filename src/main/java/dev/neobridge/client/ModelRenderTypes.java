package dev.neobridge.client;

import dev.neobridge.NeoBridge;
import dev.neobridge.NeoModManager;
import dev.neobridge.compat.client.ModelExt;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.Reader;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import net.fabricmc.fabric.api.blockrenderlayer.v1.BlockRenderLayerMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.model.UnbakedBlockStateModel;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.GsonHelper;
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
   private static final Set<Block> INFERRED = ConcurrentHashMap.newKeySet();

   private ModelRenderTypes() {
   }

   /** No fim do carregamento dos modelos (num fio de trabalho): o "render_type" dos modelos de cada bloco NeoForge. */
   public static void collect(Map<ModelResourceLocation, UnbakedBlockStateModel> topLevel, Map<ResourceLocation, UnbakedModel> models) {
      if (!NeoModManager.hasMods()) {
         return;
      }

      Map<Block, Integer> found = new HashMap<>();
      ResourceManager resources = Minecraft.getInstance().getResourceManager();
      Map<ResourceLocation, Integer> known = new HashMap<>();
      topLevel.forEach((location, unbaked) -> {
         // so os estados de blocos ("" ou "facing=north,..."); "inventory" sao itens e os outros, modelos avulsos
         String variant = location.variant();
         if ((variant.isEmpty() || variant.contains("=")) && NeoModManager.isNeoForgeMod(location.id().getNamespace())) {
            BuiltInRegistries.BLOCK.getOptional(location.id()).ifPresent(block -> {
               unbaked.resolveDependencies(dependency -> {
                  int rank = rank(dependency, resources, known);
                  if (rank > 0) {
                     found.merge(block, rank, Math::max);
                  }

                  return models.get(dependency);
               });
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
            INFERRED.add(block);
            changed++;
         }
      }

      if (changed > 0) {
         NeoBridge.LOG.info("{} bloco(s) de mods NeoForge ficam na camada que os seus modelos pedem (recortada ou translucida)", changed);
      }
   }

   /**
    * A camada deste bloco foi deduzida aqui. Para o NeoForge ele continua na solida, e um modelo sem camada propria
    * (o item, ou o bloco por baixo de um disfarce) tem de responder isso: os cabos disfarcados do Tom's Storage so se
    * desenham se a camada do modelo de baixo for a solida.
    */
   public static boolean inferred(Block block) {
      return INFERRED.contains(block);
   }

   /** A camada mais permissiva que o modelo declara pelo getRenderTypes do NeoForge (0 se nao declara). */
   private static int declared(BakedModel model, BlockState state, RandomSource random) {
      try {
         ChunkRenderTypeSet types = ModelExt.getRenderTypes(model, state, random, net.neoforged.neoforge.client.model.data.ModelData.EMPTY);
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

   /**
    * O "render_type" de um modelo, lido do proprio JSON: o BlockModel da vanilla deita a chave fora (quem a guarda e o
    * patch do NeoForge). Sem ela vale a do pai; num modelo composto conta a mais permissiva dos filhos.
    */
   private static int rank(ResourceLocation model, ResourceManager resources, Map<ResourceLocation, Integer> known) {
      Integer cached = known.get(model);
      if (cached != null) {
         return cached;
      }

      known.put(model, 0); // um pai que aponte para si proprio nao anda em circulos
      int best = 0;
      ResourceLocation file = model.withPath(path -> "models/" + path + ".json");
      if (resources.getResource(file).isPresent()) {
         try (Reader reader = resources.openAsReader(file)) {
            best = rank(GsonHelper.parse(reader), resources, known);
         } catch (Exception e) {
            NeoBridge.LOG.debug("render_type de {} ilegivel", model, e);
         }
      }

      known.put(model, best);
      return best;
   }

   private static int rank(JsonObject json, ResourceManager resources, Map<ResourceLocation, Integer> known) {
      int best = 0;
      if (json.has("render_type")) {
         best = rank(ResourceLocation.tryParse(GsonHelper.getAsString(json, "render_type")));
      } else if (json.has("parent")) {
         best = rank(json.get("parent"), resources, known);
      }

      if (json.get("children") instanceof JsonObject children) {
         for (Map.Entry<String, JsonElement> child : children.entrySet()) {
            best = Math.max(best, rank(child.getValue(), resources, known));
         }
      }

      return best;
   }

   /** Um filho ou um pai: o nome de outro modelo, ou o proprio modelo escrito ali. */
   private static int rank(JsonElement model, ResourceManager resources, Map<ResourceLocation, Integer> known) {
      if (model instanceof JsonObject inline) {
         return rank(inline, resources, known);
      }

      ResourceLocation id = ResourceLocation.tryParse(model.getAsString());
      return id == null ? 0 : rank(id, resources, known);
   }

   private static int rank(@Nullable ResourceLocation type) {
      return type != null && type.getNamespace().equals(ResourceLocation.DEFAULT_NAMESPACE) ? Math.max(0, ORDER.indexOf(type.getPath())) : 0;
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
