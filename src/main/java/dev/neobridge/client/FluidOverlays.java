package dev.neobridge.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.fabricmc.fabric.api.client.render.fluid.v1.SimpleFluidRenderHandler;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.model.pipeline.VertexConsumerWrapper;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import org.joml.Matrix4f;
import dev.neobridge.ext.BehaviourOverrides;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.render.fluid.v1.FluidRenderHandlerRegistry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.EmptyBlockAndTintGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.common.extensions.IBlockExtension;

/** Blocos de mods por tras dos quais a agua se desenha como atras do vidro (shouldDisplayFluidOverlay). */
public final class FluidOverlays {
   private FluidOverlays() {
   }

   public static void install() {
      ClientLifecycleEvents.CLIENT_STARTED.register(client -> {
         for (Block block : BuiltInRegistries.BLOCK) {
            if (BehaviourOverrides.FLUID_OVERLAY.in(block)) {
               // shortcut: a Fabric API decide por bloco, nao por posicao; chega enquanto nenhum mod olhar para o mundo aqui
               FluidRenderHandlerRegistry.INSTANCE.setBlockTransparency(block, overlay(block));
            }
         }
      });
   }

   private static boolean overlay(Block block) {
      try {
         return ((IBlockExtension)block).shouldDisplayFluidOverlay(
            block.defaultBlockState(), EmptyBlockAndTintGetter.INSTANCE, BlockPos.ZERO, Fluids.WATER.defaultFluidState()
         );
      } catch (RuntimeException e) {
         return false;
      }
   }

   /** O desenho da agua sobre a camara, com a textura do fluido do mod (ScreenEffectRenderer.renderFluid do NeoForge). */
   public static void renderOverlay(Minecraft minecraft, PoseStack poseStack, MultiBufferSource buffers, ResourceLocation texture) {
      LocalPlayer player = minecraft.player;
      BlockPos eyes = BlockPos.containing(player.getX(), player.getEyeY(), player.getZ());
      float light = LightTexture.getBrightness(player.level().dimensionType(), player.level().getMaxLocalRawBrightness(eyes));
      int color = ARGB.colorFromFloat(0.1F, light, light, light);
      float u = -player.getYRot() / 64.0F;
      float v = player.getXRot() / 64.0F;
      Matrix4f pose = poseStack.last().pose();
      VertexConsumer out = buffers.getBuffer(RenderType.blockScreenEffect(texture));
      out.addVertex(pose, -1.0F, -1.0F, -0.5F).setUv(4.0F + u, 4.0F + v).setColor(color);
      out.addVertex(pose, 1.0F, -1.0F, -0.5F).setUv(u, 4.0F + v).setColor(color);
      out.addVertex(pose, 1.0F, 1.0F, -0.5F).setUv(u, v).setColor(color);
      out.addVertex(pose, -1.0F, 1.0F, -0.5F).setUv(4.0F + u, v).setColor(color);
   }

   /** Desenha um fluido com o que o mod responde para cada sitio: textura, cor ou o desenho todo. */
   public static final class Handler extends SimpleFluidRenderHandler {
      private final IClientFluidTypeExtensions extensions;
      private TextureAtlas atlas;

      public Handler(IClientFluidTypeExtensions extensions, ResourceLocation still, ResourceLocation flowing, ResourceLocation overlay, int tint) {
         super(still, flowing, overlay, tint);
         this.extensions = extensions;
      }

      @Override
      public void reloadTextures(TextureAtlas atlas) {
         super.reloadTextures(atlas);
         this.atlas = atlas;
      }

      @Override
      public TextureAtlasSprite[] getFluidSprites(BlockAndTintGetter view, BlockPos pos, FluidState state) {
         TextureAtlasSprite[] all = super.getFluidSprites(view, pos, state);
         if (view == null || pos == null || this.atlas == null) {
            return all;
         }

         ResourceLocation still = this.extensions.getStillTexture(state, view, pos);
         ResourceLocation flowing = this.extensions.getFlowingTexture(state, view, pos);
         if (still == null || flowing == null || still.equals(this.stillTexture) && flowing.equals(this.flowingTexture)) {
            return all;
         }

         all = all.clone();
         all[0] = this.atlas.getSprite(still);
         all[1] = this.atlas.getSprite(flowing);
         return all;
      }

      @Override
      public int getFluidColor(BlockAndTintGetter view, BlockPos pos, FluidState state) {
         return view == null || pos == null ? this.extensions.getTintColor() : this.extensions.getTintColor(state, view, pos);
      }

      @Override
      public void renderFluid(BlockPos pos, BlockAndTintGetter view, VertexConsumer out, BlockState block, FluidState state) {
         if (!this.extensions.renderFluid(state, view, pos, out, block)) {
            int alpha = ARGB.alpha(this.getFluidColor(view, pos, state)); // a vanilla e o Fabric so usam o RGB da cor
            super.renderFluid(pos, view, alpha == 255 ? out : new VertexConsumerWrapper(out) {
               @Override
               public VertexConsumer setColor(int r, int g, int b, int a) {
                  return super.setColor(r, g, b, alpha);
               }
            }, block, state);
         }
      }
   }
}
