/*
 * Part of the NeoForge / Minecraft Forge API, reimplemented for Fabric by the NeoBridge contributors (2026).
 * SPDX-License-Identifier: LGPL-2.1-only
 */

package net.neoforged.neoforge.client.model.generators;

import java.util.concurrent.CompletableFuture;
import java.util.function.BiFunction;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public abstract class ModelProvider<T extends ModelBuilder<T>> implements DataProvider {
   public static final String BLOCK_FOLDER = "block";
   public static final String ITEM_FOLDER = "item";
   protected final String modid;
   protected final String folder;
   protected final BiFunction<ResourceLocation, ExistingFileHelper, T> factory;
   public final ExistingFileHelper existingFileHelper;

   protected ModelProvider(PackOutput output, String modid, String folder, BiFunction<ResourceLocation, ExistingFileHelper, T> factory, ExistingFileHelper existingFileHelper) {
      this.modid = modid;
      this.folder = folder;
      this.factory = factory;
      this.existingFileHelper = existingFileHelper;
   }

   protected abstract void registerModels();

   public T getBuilder(String path) {
      ResourceLocation loc = path.contains(":") ? ResourceLocation.parse(path) : ResourceLocation.fromNamespaceAndPath(this.modid, path);
      return this.factory.apply(loc.withPrefix(loc.getPath().contains("/") ? "" : this.folder + "/"), this.existingFileHelper);
   }

   public ResourceLocation modLoc(String name) {
      return ResourceLocation.fromNamespaceAndPath(this.modid, name);
   }

   public ResourceLocation mcLoc(String name) {
      return ResourceLocation.withDefaultNamespace(name);
   }

   public T withExistingParent(String name, String parent) {
      return this.withExistingParent(name, this.mcLoc(parent));
   }

   public T withExistingParent(String name, ResourceLocation parent) {
      return this.getBuilder(name).parent(this.getExistingFile(parent));
   }

   public T singleTexture(String name, ResourceLocation parent, ResourceLocation texture) {
      return this.singleTexture(name, parent, "texture", texture);
   }

   public T singleTexture(String name, ResourceLocation parent, String textureKey, ResourceLocation texture) {
      return this.withExistingParent(name, parent);
   }

   public T cubeAll(String name, ResourceLocation texture) {
      return this.getBuilder(name);
   }

   public T cube(String name, ResourceLocation down, ResourceLocation up, ResourceLocation north, ResourceLocation south, ResourceLocation east, ResourceLocation west) {
      return this.getBuilder(name);
   }

   public T cross(String name, ResourceLocation cross) {
      return this.getBuilder(name);
   }

   public T cubeBottomTop(String name, ResourceLocation side, ResourceLocation bottom, ResourceLocation top) {
      return this.getBuilder(name);
   }

   public T cubeColumn(String name, ResourceLocation side, ResourceLocation end) {
      return this.getBuilder(name);
   }

   public T cubeColumnHorizontal(String name, ResourceLocation side, ResourceLocation end) {
      return this.getBuilder(name);
   }

   public T slab(String name, ResourceLocation side, ResourceLocation bottom, ResourceLocation top) {
      return this.getBuilder(name);
   }

   public T slabTop(String name, ResourceLocation side, ResourceLocation bottom, ResourceLocation top) {
      return this.getBuilder(name);
   }

   public T stairs(String name, ResourceLocation side, ResourceLocation bottom, ResourceLocation top) {
      return this.getBuilder(name);
   }

   public T stairsInner(String name, ResourceLocation side, ResourceLocation bottom, ResourceLocation top) {
      return this.getBuilder(name);
   }

   public T stairsOuter(String name, ResourceLocation side, ResourceLocation bottom, ResourceLocation top) {
      return this.getBuilder(name);
   }

   public T wallInventory(String name, ResourceLocation wall) {
      return this.getBuilder(name);
   }

   public T nested() {
      return this.factory.apply(ResourceLocation.fromNamespaceAndPath("dummy", "dummy"), this.existingFileHelper);
   }

   public ModelFile.ExistingModelFile getExistingFile(ResourceLocation path) {
      return new ModelFile.ExistingModelFile(path, this.existingFileHelper);
   }

   @Override
   public CompletableFuture<?> run(CachedOutput cache) {
      throw ExistingFileHelper.unsupported();
   }
}
