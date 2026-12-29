/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.model.generators;

import java.util.concurrent.CompletableFuture;
import java.util.List;
import java.util.ArrayList;
import com.google.gson.JsonElement;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public abstract class BlockStateProvider implements DataProvider {
   private final String modid;
   private final BlockModelProvider blockModels;
   private final ItemModelProvider itemModels;

   public BlockStateProvider(PackOutput output, String modid, ExistingFileHelper exFileHelper) {
      this.modid = modid;
      this.blockModels = new BlockModelProvider(output, modid, exFileHelper) {
         @Override
         protected void registerModels() {
         }
      };
      this.itemModels = new ItemModelProvider(output, modid, exFileHelper) {
         @Override
         protected void registerModels() {
         }
      };
   }

   protected abstract void registerStatesAndModels();

   public BlockModelProvider models() {
      return this.blockModels;
   }

   public ItemModelProvider itemModels() {
      return this.itemModels;
   }

   public ResourceLocation modLoc(String name) {
      return ResourceLocation.fromNamespaceAndPath(this.modid, name);
   }

   public ResourceLocation mcLoc(String name) {
      return ResourceLocation.withDefaultNamespace(name);
   }

   public VariantBlockStateBuilder getVariantBuilder(Block b) {
      return new VariantBlockStateBuilder(b);
   }

   public MultiPartBlockStateBuilder getMultipartBuilder(Block b) {
      return new MultiPartBlockStateBuilder(b);
   }

   public void simpleBlock(Block block) {
   }

   public void simpleBlock(Block block, ModelFile model) {
   }

   // geracao de dados nao corre no jogo: estes metodos so existem para os mods carregarem as suas classes de datagen
   protected final java.util.Map<Block, Object> registeredBlocks = new java.util.LinkedHashMap<>();

   public ResourceLocation blockTexture(Block block) {
      ResourceLocation key = net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(block);
      return ResourceLocation.fromNamespaceAndPath(key.getNamespace(), ModelProvider.BLOCK_FOLDER + "/" + key.getPath());
   }

   public ModelFile cubeAll(Block block) {
      return new ModelFile.UncheckedModelFile(this.blockTexture(block));
   }

   public void simpleBlockItem(Block block, ModelFile model) {
   }

   public void slabBlock(net.minecraft.world.level.block.SlabBlock block, ModelFile bottom, ModelFile top, ModelFile doubleslab) {
   }

   public void stairsBlock(net.minecraft.world.level.block.StairBlock block, ModelFile stairs, ModelFile stairsInner, ModelFile stairsOuter) {
   }

   public void wallBlock(net.minecraft.world.level.block.WallBlock block, ResourceLocation texture) {
   }

   public void wallBlock(net.minecraft.world.level.block.WallBlock block, String baseName, ResourceLocation texture) {
   }

   public void simpleBlock(Block block, ConfiguredModel... models) {
   }

   public void axisBlock(net.minecraft.world.level.block.RotatedPillarBlock block, ResourceLocation side, ResourceLocation end) {
   }

   public void directionalBlock(Block block, java.util.function.Function<net.minecraft.world.level.block.state.BlockState, ModelFile> modelFunc) {
   }

   public void horizontalBlock(Block block, java.util.function.Function<net.minecraft.world.level.block.state.BlockState, ModelFile> modelFunc) {
   }

   public void horizontalBlock(Block block, ModelFile model) {
   }

   public void horizontalBlock(Block block, ModelFile model, int angleOffset) {
   }

   public void horizontalFaceBlock(Block block, java.util.function.Function<net.minecraft.world.level.block.state.BlockState, ModelFile> modelFunc) {
   }

   public void horizontalFaceBlock(Block block, ModelFile model) {
   }

   public void slabBlock(net.minecraft.world.level.block.SlabBlock block, ResourceLocation doubleslab, ResourceLocation side, ResourceLocation bottom, ResourceLocation top) {
   }

   public void stairsBlock(net.minecraft.world.level.block.StairBlock block, ResourceLocation texture) {
   }

   public void stairsBlock(net.minecraft.world.level.block.StairBlock block, ResourceLocation side, ResourceLocation bottom, ResourceLocation top) {
   }

   public void paneBlock(net.minecraft.world.level.block.IronBarsBlock block, ResourceLocation pane, ResourceLocation edge) {
   }

   public void paneBlock(
      net.minecraft.world.level.block.IronBarsBlock block, ModelFile post, ModelFile side, ModelFile sideAlt, ModelFile noSide, ModelFile noSideAlt
   ) {
   }

   public void doorBlock(
      net.minecraft.world.level.block.DoorBlock block,
      ModelFile bottomLeft,
      ModelFile bottomLeftOpen,
      ModelFile bottomRight,
      ModelFile bottomRightOpen,
      ModelFile topLeft,
      ModelFile topLeftOpen,
      ModelFile topRight,
      ModelFile topRightOpen
   ) {
   }

   public void trapdoorBlock(net.minecraft.world.level.block.TrapDoorBlock block, ModelFile bottom, ModelFile top, ModelFile open, boolean orientable) {
   }

   public void directionalBlock(Block block, ModelFile model) {
   }

   @Override
   public CompletableFuture<?> run(CachedOutput cache) {
      throw ExistingFileHelper.unsupported();
   }

   @Override
   public String getName() {
      return "Block States: " + this.modid;
   }

   /** Uma lista de modelos configurados. Como o resto do datagen, guarda o que lhe dao e nao escreve nada. */
   public static class ConfiguredModelList {
      private final List<ConfiguredModel> models;

      private ConfiguredModelList(List<ConfiguredModel> models) {
         this.models = List.copyOf(models);
      }

      public ConfiguredModelList(ConfiguredModel model) {
         this(List.of(model));
      }

      public ConfiguredModelList(ConfiguredModel... models) {
         this(List.of(models));
      }

      public JsonElement toJSON() {
         throw ExistingFileHelper.unsupported();
      }

      public ConfiguredModelList append(ConfiguredModel... models) {
         List<ConfiguredModel> juntos = new ArrayList<>(this.models);
         juntos.addAll(List.of(models));
         return new ConfiguredModelList(juntos);
      }
   }
}
