package dev.neobridge.mixin.client;

import dev.neobridge.client.GeometryLoaders;
import java.util.function.Function;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.ItemOverrides;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.model.geometry.IUnbakedGeometry;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A geometria de um mod presa ao modelo JSON coze o modelo, como no BlockModel do NeoForge (ver GeometryLoaders). */
@Mixin(BlockModel.class)
abstract class BlockModelGeometryMixin implements GeometryLoaders.Holder {
   @Shadow
   @Nullable
   protected BlockModel parent;
   @Unique
   private IUnbakedGeometry<?> neobridge$geometry;
   @Unique
   private ResourceLocation neobridge$renderType;

   @Override
   public void neobridge$setGeometry(IUnbakedGeometry<?> geometry) {
      this.neobridge$geometry = geometry;
   }

   @Override
   public void neobridge$setRenderType(@Nullable ResourceLocation renderType) {
      this.neobridge$renderType = renderType;
   }

   @Override
   public IUnbakedGeometry<?> neobridge$ownGeometry() {
      return this.neobridge$geometry;
   }

   @Override
   public ResourceLocation neobridge$ownRenderType() {
      return this.neobridge$renderType;
   }

   @Override
   public BlockModel neobridge$parent() {
      return this.parent;
   }

   @Inject(method = "resolveParents", at = @At("TAIL"))
   private void neobridge$resolveGeometry(Function<ResourceLocation, UnbakedModel> resolver, CallbackInfo ci) {
      if (this.neobridge$geometry != null) {
         BlockModel self = (BlockModel)(Object)this;
         this.neobridge$geometry.resolveParents(resolver, new GeometryLoaders.Context(self, true, GeometryLoaders.renderType(self)));
      }
   }

   /**
    * Os dois caminhos do vanilla passam aqui: o bake normal e o dos modelos "item/generated", em que this e o modelo que o
    * ItemModelGenerator criou e o original (com a geometria) vem em model.
    */
   @Inject(
      method = "bake(Lnet/minecraft/client/resources/model/ModelBaker;Lnet/minecraft/client/renderer/block/model/BlockModel;Ljava/util/function/Function;Lnet/minecraft/client/resources/model/ModelState;Z)Lnet/minecraft/client/resources/model/BakedModel;",
      at = @At("HEAD"),
      cancellable = true
   )
   private void neobridge$bakeGeometry(
      ModelBaker baker,
      BlockModel model,
      Function<Material, TextureAtlasSprite> spriteGetter,
      ModelState state,
      boolean guiLight3d,
      CallbackInfoReturnable<BakedModel> cir
   ) {
      BlockModel owner = GeometryLoaders.withGeometry((BlockModel)(Object)this);
      if (owner == null) {
         owner = GeometryLoaders.withGeometry(model);
      }

      if (owner != null) {
         GeometryLoaders.Holder holder = (GeometryLoaders.Holder)owner;
         ItemOverrides overrides = model.getOverrides().isEmpty() ? ItemOverrides.EMPTY : new ItemOverrides(baker, model, model.getOverrides());
         cir.setReturnValue(
            holder.neobridge$ownGeometry().bake(new GeometryLoaders.Context(model, guiLight3d, GeometryLoaders.renderType(model)), baker, spriteGetter, state, overrides)
         );
      }
   }
}
