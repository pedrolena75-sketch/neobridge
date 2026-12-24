package net.neoforged.neoforge.client.textures;

public final class FluidSpriteCache {
   private static java.util.Map<net.minecraft.resources.ResourceLocation, net.minecraft.client.renderer.texture.TextureAtlasSprite> textureLookup;
   private static net.minecraft.client.renderer.texture.TextureAtlasSprite missingSprite;
   private FluidSpriteCache() {
   }
   public static net.minecraft.client.renderer.texture.TextureAtlasSprite[] getFluidSprites(net.minecraft.world.level.BlockAndTintGetter p0, net.minecraft.core.BlockPos p1, net.minecraft.world.level.material.FluidState p2) {
      return (net.minecraft.client.renderer.texture.TextureAtlasSprite[])dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.texture.TextureAtlasSprite[].class, null, FluidSpriteCache.class, "net/neoforged/neoforge/client/textures/FluidSpriteCache", "getFluidSprites");
   }
   public static net.minecraft.client.renderer.texture.TextureAtlasSprite getSprite(net.minecraft.resources.ResourceLocation p0) {
      return (net.minecraft.client.renderer.texture.TextureAtlasSprite)dev.neobridge.runtime.LateLink.stub(net.minecraft.client.renderer.texture.TextureAtlasSprite.class, null, FluidSpriteCache.class, "net/neoforged/neoforge/client/textures/FluidSpriteCache", "getSprite");
   }
   public static void reload() {
   }
}
