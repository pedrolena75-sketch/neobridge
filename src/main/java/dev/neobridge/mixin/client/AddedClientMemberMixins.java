package dev.neobridge.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import dev.neobridge.event.BridgeEventBus;
import java.util.Map;
import java.util.Set;
import java.util.function.Consumer;
import net.minecraft.client.Camera;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.animation.AnimationDefinition;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.model.Model;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.entity.animation.json.AnimationHolder;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.extensions.IBlockStateExtension;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** O mesmo que o AddedMemberMixins, para o cliente. */
public final class AddedClientMemberMixins {
   private AddedClientMemberMixins() {
   }

   @Mixin(Camera.class)
   public abstract static class Cameras {
      @Shadow
      private boolean initialized;
      @Shadow
      private BlockGetter level;
      @Shadow
      private Vec3 position;
      @Shadow
      @Final
      private BlockPos.MutableBlockPos blockPosition;

      public BlockState getBlockAtCamera() {
         return !this.initialized
            ? Blocks.AIR.defaultBlockState()
            : ((IBlockStateExtension)this.level.getBlockState(this.blockPosition)).getStateAtViewpoint(this.level, this.blockPosition, this.position);
      }
   }

   @Mixin(MouseHandler.class)
   public abstract static class Mouse {
      @Shadow
      private double accumulatedDX;
      @Shadow
      private double accumulatedDY;

      public double getXVelocity() {
         return this.accumulatedDX;
      }

      public double getYVelocity() {
         return this.accumulatedDY;
      }
   }

   @Mixin(ParticleEngine.class)
   public abstract static class Particles {
      @Shadow
      @Final
      private Map<ParticleRenderType, java.util.Queue<Particle>> particles;

      public void iterateParticles(Consumer<Particle> consumer) {
         this.particles.forEach((type, queue) -> {
            if (type != ParticleRenderType.NO_RENDER) {
               queue.forEach(consumer);
            }
         });
      }
   }

   @Mixin(TextureAtlas.class)
   public abstract static class Atlas {
      @Shadow
      private Map<ResourceLocation, TextureAtlasSprite> texturesByName;

      public Map<ResourceLocation, TextureAtlasSprite> getTextures() {
         return java.util.Collections.unmodifiableMap(this.texturesByName);
      }
   }

   @Mixin(LevelRenderer.class)
   public abstract static class LevelBlocks {
      @Shadow
      @Final
      private it.unimi.dsi.fastutil.objects.ObjectArrayList<SectionRenderDispatcher.RenderSection> visibleSections;
      @Shadow
      @Final
      private Set<BlockEntity> globalBlockEntities;

      public void iterateVisibleBlockEntities(Consumer<BlockEntity> consumer) {
         for (SectionRenderDispatcher.RenderSection section : this.visibleSections) {
            section.getCompiled().getRenderableBlockEntities().forEach(consumer);
         }

         synchronized (this.globalBlockEntities) {
            this.globalBlockEntities.forEach(consumer);
         }
      }
   }

   @Mixin(EditBox.class)
   public abstract static class TextBoxes {
      @Unique
      private boolean neobridge$shadow = true;

      public void setTextShadow(boolean shadow) {
         this.neobridge$shadow = shadow;
      }

      public boolean getTextShadow() {
         return this.neobridge$shadow;
      }

      @WrapOperation(method = "renderWidget", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/util/FormattedCharSequence;III)I"))
      private int neobridge$text(GuiGraphics graphics, Font font, FormattedCharSequence text, int x, int y, int color, Operation<Integer> original) {
         return this.neobridge$shadow ? original.call(graphics, font, text, x, y, color) : graphics.drawString(font, text, x, y, color, false);
      }

      @WrapOperation(method = "renderWidget", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Lnet/minecraft/network/chat/Component;III)I"))
      private int neobridge$hint(GuiGraphics graphics, Font font, Component text, int x, int y, int color, Operation<Integer> original) {
         return this.neobridge$shadow ? original.call(graphics, font, text, x, y, color) : graphics.drawString(font, text, x, y, color, false);
      }

      @WrapOperation(method = "renderWidget", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;drawString(Lnet/minecraft/client/gui/Font;Ljava/lang/String;III)I"))
      private int neobridge$plain(GuiGraphics graphics, Font font, String text, int x, int y, int color, Operation<Integer> original) {
         return this.neobridge$shadow ? original.call(graphics, font, text, x, y, color) : graphics.drawString(font, text, x, y, color, false);
      }
   }

   @Mixin(Model.class)
   public abstract static class Models {
      @Shadow
      protected abstract void animateWalk(AnimationDefinition animation, float swing, float amount, float speed, float scale);

      @Shadow
      protected abstract void applyStatic(AnimationDefinition animation);

      protected void animateWalk(AnimationHolder animation, float swing, float amount, float speed, float scale) {
         this.animateWalk(animation.get(), swing, amount, speed, scale);
      }

      protected void applyStatic(AnimationHolder animation) {
         this.applyStatic(animation.get());
      }
   }

   @Mixin(Screen.class)
   public abstract static class Backgrounds {
      @Inject(method = "renderBackground", at = @At("TAIL"))
      private void neobridge$drawn(GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
         if (BridgeEventBus.heard(ScreenEvent.BackgroundRendered.class)) {
            NeoForge.EVENT_BUS.post(new ScreenEvent.BackgroundRendered((Screen)(Object)this, graphics));
         }
      }
   }
}
