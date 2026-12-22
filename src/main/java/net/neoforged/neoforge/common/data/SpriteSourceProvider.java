package net.neoforged.neoforge.common.data;

import java.util.concurrent.CompletableFuture;
import net.minecraft.client.renderer.texture.atlas.SpriteSource;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceLocation;

public abstract class SpriteSourceProvider implements DataProvider {
   protected static final ResourceLocation BLOCKS_ATLAS = ResourceLocation.withDefaultNamespace("blocks");
   protected static final ResourceLocation CHESTS_ATLAS = ResourceLocation.withDefaultNamespace("chests");
   private final String modid;

   public SpriteSourceProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> lookupProvider, String modId, ExistingFileHelper existingFileHelper) {
      this.modid = modId;
   }

   protected abstract void gather();

   protected final SpriteSourceProvider.SourceList atlas(ResourceLocation id) {
      return new SpriteSourceProvider.SourceList();
   }

   @Override
   public CompletableFuture<?> run(CachedOutput cache) {
      throw ExistingFileHelper.unsupported();
   }

   @Override
   public String getName() {
      return "Sprite Sources: " + this.modid;
   }

   protected static final class SourceList {
      public SpriteSourceProvider.SourceList addSource(SpriteSource source) {
         return this;
      }
   }
}
