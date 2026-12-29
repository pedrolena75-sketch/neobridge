package net.neoforged.neoforge.client.extensions.common;

import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandler;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.fluids.FluidStack;

/** Texturas e cor de fluidos, lidas do FluidRenderHandlerRegistry do Fabric. */
public interface IClientFluidTypeExtensions {
   IClientFluidTypeExtensions DEFAULT = new IClientFluidTypeExtensions() {
   };
   java.util.Map<net.neoforged.neoforge.fluids.FluidType, IClientFluidTypeExtensions> NEOBRIDGE$BY_TYPE = new java.util.IdentityHashMap<>();

   static IClientFluidTypeExtensions of(net.neoforged.neoforge.fluids.FluidType type) {
      return NEOBRIDGE$BY_TYPE.getOrDefault(type, DEFAULT);
   }

   /** Os fluidos de um mod com as texturas das extensoes dele, se nao tiverem ja quem os desenhe. */
   static void neobridge$registerRenderer(Fluid fluid, IClientFluidTypeExtensions extensions) {
      ResourceLocation still = extensions.getStillTexture();
      ResourceLocation flowing = extensions.getFlowingTexture();
      if (still != null && flowing != null && FluidRenderHandlerRegistry.INSTANCE.get(fluid) == null) {
         // o SimpleFluidRenderHandler guarda uma cor fixa, mas a extensao sabe dar a cor do sitio (bioma, conteudo do
         // fluido); fica-se-lhe com os sprites e pergunta-se-lhe a cor em cada bloco
         FluidRenderHandlerRegistry.INSTANCE.register(
            fluid,
            new net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler(
               still, flowing, extensions.getOverlayTexture(), extensions.getTintColor()
            ) {
               @Override
               public int getFluidColor(BlockAndTintGetter view, BlockPos pos, FluidState state) {
                  return view == null || pos == null ? extensions.getTintColor() : extensions.getTintColor(state, view, pos);
               }

               @Override
               public void renderFluid(
                  BlockPos pos, BlockAndTintGetter world, com.mojang.blaze3d.vertex.VertexConsumer vertices, net.minecraft.world.level.block.state.BlockState block, FluidState state
               ) {
                  if (!extensions.renderFluid(state, world, pos, vertices, block)) {
                     // o jogo e o Fabric so usam o RGB da cor: a transparencia que o mod pediu perdia-se
                     int alpha = this.getFluidColor(world, pos, state) >>> 24;
                     super.renderFluid(pos, world, alpha == 255 ? vertices : new net.neoforged.neoforge.client.model.pipeline.VertexConsumerWrapper(vertices) {
                        @Override
                        public com.mojang.blaze3d.vertex.VertexConsumer setColor(int r, int g, int b, int a) {
                           return super.setColor(r, g, b, alpha);
                        }
                     }, block, state);
                  }
               }
            }
         );
      }
   }

   static IClientFluidTypeExtensions of(FluidState state) {
      return of(state.getType());
   }

   static IClientFluidTypeExtensions of(Fluid fluid) {
      IClientFluidTypeExtensions registered = NEOBRIDGE$BY_TYPE.get(((net.neoforged.neoforge.common.extensions.IFluidExtension)fluid).getFluidType());
      if (registered != null) {
         return registered;
      }

      FluidRenderHandler handler = FluidRenderHandlerRegistry.INSTANCE.get(fluid);
      if (handler == null) {
         return DEFAULT;
      }

      return new IClientFluidTypeExtensions() {
         private TextureAtlasSprite sprite(int index) {
            TextureAtlasSprite[] sprites = handler.getFluidSprites(null, null, fluid.defaultFluidState());
            return sprites != null && sprites.length > index ? sprites[index] : null;
         }

         @Override
         public int getTintColor() {
            return handler.getFluidColor(null, null, fluid.defaultFluidState()) | 0xFF000000;
         }

         @Override
         public int getTintColor(FluidState state, BlockAndTintGetter getter, BlockPos pos) {
            return handler.getFluidColor(getter, pos, state) | 0xFF000000;
         }

         @Override
         public ResourceLocation getStillTexture() {
            TextureAtlasSprite s = this.sprite(0);
            return s == null ? null : s.contents().name();
         }

         @Override
         public ResourceLocation getFlowingTexture() {
            TextureAtlasSprite s = this.sprite(1);
            return s == null ? null : s.contents().name();
         }

         @Override
         public ResourceLocation getOverlayTexture() {
            TextureAtlasSprite s = this.sprite(2);
            return s == null ? null : s.contents().name();
         }
      };
   }

   default int getTintColor() {
      return 0xFFFFFFFF;
   }

   default int getTintColor(FluidStack stack) {
      return this.getTintColor();
   }

   default int getTintColor(FluidState state, BlockAndTintGetter getter, BlockPos pos) {
      return this.getTintColor();
   }

   default ResourceLocation getStillTexture() {
      return null;
   }

   default ResourceLocation getStillTexture(FluidStack stack) {
      return this.getStillTexture();
   }

   default ResourceLocation getFlowingTexture() {
      return null;
   }

   default ResourceLocation getFlowingTexture(FluidStack stack) {
      return this.getFlowingTexture();
   }

   default ResourceLocation getOverlayTexture() {
      return null;
   }

   default ResourceLocation getRenderOverlayTexture(net.minecraft.client.Minecraft mc) {
      return null;
   }

   default ResourceLocation getStillTexture(FluidState state, BlockAndTintGetter getter, BlockPos pos) {
      return this.getStillTexture();
   }

   default ResourceLocation getFlowingTexture(FluidState state, BlockAndTintGetter getter, BlockPos pos) {
      return this.getFlowingTexture();
   }

   default ResourceLocation getOverlayTexture(FluidState state, BlockAndTintGetter getter, BlockPos pos) {
      return this.getOverlayTexture();
   }

   default ResourceLocation getOverlayTexture(FluidStack stack) {
      return this.getOverlayTexture();
   }

   default org.joml.Vector3f modifyFogColor(
      net.minecraft.client.Camera camera,
      float partialTick,
      net.minecraft.client.multiplayer.ClientLevel level,
      int renderDistance,
      float darkenWorldAmount,
      org.joml.Vector3f fluidFogColor
   ) {
      return fluidFogColor;
   }

   default void modifyFogRender(
      net.minecraft.client.Camera camera,
      net.minecraft.client.renderer.FogRenderer.FogMode mode,
      float renderDistance,
      float partialTick,
      float nearDistance,
      float farDistance,
      com.mojang.blaze3d.shaders.FogShape shape
   ) {
   }

   default void renderOverlay(net.minecraft.client.Minecraft mc, com.mojang.blaze3d.vertex.PoseStack poseStack) {
      ResourceLocation texture = this.getRenderOverlayTexture(mc);
      if (texture != null) {
         dev.neobridge.client.Visuals.drawOverlay(mc, poseStack, texture);
      }
   }

   default boolean renderFluid(
      FluidState fluidState,
      BlockAndTintGetter getter,
      BlockPos pos,
      com.mojang.blaze3d.vertex.VertexConsumer vertexConsumer,
      net.minecraft.world.level.block.state.BlockState blockState
   ) {
      return false;
   }

   /** As extensoes do fluido em que a camara esta metida, ou null fora de fluidos. */
   static IClientFluidTypeExtensions neobridge$atCamera(net.minecraft.client.Camera camera) {
      net.minecraft.client.multiplayer.ClientLevel level = net.minecraft.client.Minecraft.getInstance().level;
      BlockPos pos = camera.getBlockPosition();
      FluidState state = level == null ? null : level.getFluidState(pos);
      return state != null && !state.isEmpty() && camera.getPosition().y < pos.getY() + state.getHeight(level, pos) ? of(state) : null;
   }
}
