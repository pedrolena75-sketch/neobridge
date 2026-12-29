/*
 * Copyright (c) Forge Development LLC and contributors
 * SPDX-License-Identifier: LGPL-2.1-only
 * Modified by the NeoBridge contributors (2026) to run on Fabric.
 */

package net.neoforged.neoforge.client.extensions.common;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.FogParameters;
import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Vector4f;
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

   static IClientFluidTypeExtensions of(net.neoforged.neoforge.fluids.FluidType type) {
      return ClientExtensionsManager.FLUID_TYPE_EXTENSIONS.getOrDefault(type, DEFAULT);
   }

   /** Os fluidos de um mod com as texturas das extensoes dele, se nao tiverem ja quem os desenhe. */
   static void neobridge$registerRenderer(Fluid fluid, IClientFluidTypeExtensions extensions) {
      ResourceLocation still = extensions.getStillTexture();
      ResourceLocation flowing = extensions.getFlowingTexture();
      if (still != null && flowing != null && FluidRenderHandlerRegistry.INSTANCE.get(fluid) == null) {
         FluidRenderHandlerRegistry.INSTANCE.register(
            fluid, new dev.neobridge.client.FluidOverlays.Handler(extensions, still, flowing, extensions.getOverlayTexture(), extensions.getTintColor())
         );
      }
   }

   static IClientFluidTypeExtensions of(FluidState state) {
      return of(state.getType());
   }

   static IClientFluidTypeExtensions of(Fluid fluid) {
      IClientFluidTypeExtensions registered = ClientExtensionsManager.FLUID_TYPE_EXTENSIONS.get(((net.neoforged.neoforge.common.extensions.IFluidExtension)fluid).getFluidType());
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

    default void renderOverlay(Minecraft mc, PoseStack poseStack, MultiBufferSource buffers) {
        ResourceLocation texture = this.getRenderOverlayTexture(mc);
        if (texture != null)
            dev.neobridge.client.FluidOverlays.renderOverlay(mc, poseStack, buffers, texture);
    }

    default Vector4f modifyFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance, float darkenWorldAmount, Vector4f fluidFogColor) {
        return fluidFogColor;
    }

    default FogParameters modifyFogRender(Camera camera, FogRenderer.FogMode mode, float renderDistance, float partialTick, FogParameters fogParameters) {
        return fogParameters;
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

    default boolean renderFluid(FluidState fluidState, BlockAndTintGetter getter, BlockPos pos, VertexConsumer vertexConsumer, BlockState blockState) {
        return false;
    }
}
