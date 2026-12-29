package dev.neobridge.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.MainTarget;
import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.platform.GlStateManager;
import dev.neobridge.client.Stencil;
import java.nio.IntBuffer;
import org.lwjgl.opengl.GL32;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Ecras com stencil, quando um mod o pede. */
public final class StencilMixins {
   private StencilMixins() {
   }
   @Mixin(RenderTarget.class)
   public abstract static class Targets implements Stencil.Target {
      @Shadow
      @Final
      public boolean useDepth;
      public boolean useStencil;

      @Override
      public void neobridge$useStencil() {
         this.useStencil = true;
      }

      @WrapOperation(method = "createBuffers", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/GlStateManager;_texImage2D(IIIIIIIILjava/nio/IntBuffer;)V", ordinal = 0, remap = false))
      private void neobridge$depth(
         int target, int mip, int internalFormat, int width, int height, int border, int format, int type, IntBuffer pixels, Operation<Void> original
      ) {
         if (Stencil.enabled()) {
            Stencil.texture(width, height);
         } else {
            original.call(target, mip, internalFormat, width, height, border, format, type, pixels);
         }
      }

      @WrapOperation(method = "createBuffers", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/GlStateManager;_glFramebufferTexture2D(IIIII)V", ordinal = 1, remap = false))
      private void neobridge$attach(int target, int attachment, int textureTarget, int texture, int level, Operation<Void> original) {
         original.call(target, attachment, textureTarget, texture, level);
         if (Stencil.enabled()) {
            this.useStencil = true;
            original.call(target, GL32.GL_STENCIL_ATTACHMENT, textureTarget, texture, level);
         }
      }

      @ModifyArg(method = "clear", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/GlStateManager;_clear(I)V", remap = false))
      private int neobridge$clear(int mask) {
         if (!this.useStencil) {
            return mask;
         }

         GlStateManager._clearStencil(0);
         return mask | GL32.GL_STENCIL_BUFFER_BIT;
      }
   }

   @Mixin(MainTarget.class)
   public abstract static class Main {
      @WrapOperation(method = "allocateDepthAttachment", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/GlStateManager;_texImage2D(IIIIIIIILjava/nio/IntBuffer;)V", remap = false))
      private void neobridge$depth(
         int target, int mip, int internalFormat, int width, int height, int border, int format, int type, IntBuffer pixels, Operation<Void> original
      ) {
         if (Stencil.enabled()) {
            Stencil.texture(width, height);
         } else {
            original.call(target, mip, internalFormat, width, height, border, format, type, pixels);
         }
      }

      @WrapOperation(method = "createFrameBuffer", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/platform/GlStateManager;_glFramebufferTexture2D(IIIII)V", ordinal = 1, remap = false))
      private void neobridge$attach(int target, int attachment, int textureTarget, int texture, int level, Operation<Void> original) {
         original.call(target, attachment, textureTarget, texture, level);
         if (Stencil.enabled()) {
            ((Stencil.Target)this).neobridge$useStencil();
            original.call(target, GL32.GL_STENCIL_ATTACHMENT, textureTarget, texture, level);
         }
      }
   }
}
