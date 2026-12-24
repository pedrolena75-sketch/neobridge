package net.neoforged.neoforge.client.extensions;

public interface IModelBakerExtension {
   public abstract net.minecraft.client.resources.model.UnbakedModel getTopLevelModel(net.minecraft.client.resources.model.ModelResourceLocation p0);
   public abstract net.minecraft.client.resources.model.BakedModel bake(net.minecraft.resources.ResourceLocation p0, net.minecraft.client.resources.model.ModelState p1, java.util.function.Function<net.minecraft.client.resources.model.Material, net.minecraft.client.renderer.texture.TextureAtlasSprite> p2);
   public abstract net.minecraft.client.resources.model.BakedModel bakeUncached(net.minecraft.client.resources.model.UnbakedModel p0, net.minecraft.client.resources.model.ModelState p1, java.util.function.Function<net.minecraft.client.resources.model.Material, net.minecraft.client.renderer.texture.TextureAtlasSprite> p2);
   public abstract java.util.function.Function<net.minecraft.client.resources.model.Material, net.minecraft.client.renderer.texture.TextureAtlasSprite> getModelTextureGetter();
}
