package dev.neobridge.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.platform.NativeImage;
import dev.neobridge.compat.client.ModelExt;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.SpriteContents;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Campos e metodos soltos que o NeoForge acrescenta a classes do cliente e que ha mods a usar pelo nome. */
public final class ClientMembersMixins {
   private ClientMembersMixins() {
   }
   @Mixin(EntityRenderState.class)
   public abstract static class PartialTick {
      public float partialTick;
   }

   @Mixin(EntityRenderer.class)
   public abstract static class PartialTickFill {
      @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/client/renderer/entity/state/EntityRenderState;F)V", at = @At("TAIL"))
      private void neobridge$partialTick(Entity entity, EntityRenderState state, float partialTick, CallbackInfo ci) {
         ModelExt.setPartialTick(state, partialTick);
      }
   }

   @Mixin(LevelRenderer.class)
   public abstract static class Level {
      @Shadow
      private Frustum capturedFrustum;
      @Shadow
      private Frustum cullingFrustum;

      public Frustum getFrustum() {
         return this.capturedFrustum != null ? this.capturedFrustum : this.cullingFrustum;
      }
   }

   @Mixin(AbstractTexture.class)
   public abstract static class Texture {
      @Unique
      private boolean neobridge$blur;
      @Unique
      private boolean neobridge$mipmap;
      @Unique
      private boolean neobridge$lastBlur;
      @Unique
      private boolean neobridge$lastMipmap;

      @Shadow
      public abstract void setFilter(boolean blur, boolean mipmap);

      @Inject(method = "setFilter(ZZ)V", at = @At("HEAD"))
      private void neobridge$remember(boolean blur, boolean mipmap, CallbackInfo ci) {
         this.neobridge$blur = blur;
         this.neobridge$mipmap = mipmap;
      }

      public void setBlurMipmap(boolean blur, boolean mipmap) {
         this.neobridge$lastBlur = this.neobridge$blur;
         this.neobridge$lastMipmap = this.neobridge$mipmap;
         this.setFilter(blur, mipmap);
      }

      public void restoreLastBlurMipmap() {
         this.setFilter(this.neobridge$lastBlur, this.neobridge$lastMipmap);
      }
   }

   @Mixin(SpriteContents.class)
   public abstract static class Sprite {
      @Shadow
      @Final
      private NativeImage originalImage;

      public NativeImage getOriginalImage() {
         return this.originalImage;
      }
   }

   @Mixin(TextureAtlasSprite.class)
   public abstract static class AtlasSprite {
      @Shadow
      @Final
      private SpriteContents contents;

      public int getPixelRGBA(int frame, int x, int y) {
         SpriteContents.AnimatedTexture animation = this.contents.animatedTexture;
         return animation == null
            ? this.contents.originalImage.getPixel(x, y)
            : this.contents.originalImage.getPixel(x + animation.getFrameX(frame) * this.contents.width(), y + animation.getFrameY(frame) * this.contents.height());
      }
   }

   @Mixin(UnbakedModel.GuiLight.class)
   public abstract static class GuiLight {
      @Shadow
      @Final
      private String name;

      public String getSerializedName() {
         return this.name;
      }
   }

   /** Ha ecras de mods que mudam so o que se desenha dentro da casa do inventario. */
   @Mixin(AbstractContainerScreen.class)
   public abstract static class Slots extends Screen {
      @Shadow
      protected int imageWidth;

      private Slots() {
         super(null);
      }

      @Unique
      private boolean neobridge$drawn;

      protected void renderSlotContents(GuiGraphics graphics, ItemStack stack, Slot slot, @Nullable String count) {
         if (this.neobridge$drawn) {
            return;
         }

         int seed = slot.x + slot.y * this.imageWidth;
         if (slot.isFake()) {
            graphics.renderFakeItem(stack, slot.x, slot.y, seed);
         } else {
            graphics.renderItem(stack, slot.x, slot.y, seed);
         }

         graphics.renderItemDecorations(this.font, stack, slot.x, slot.y, count);
      }

      @Inject(method = "renderSlot", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/Slot;isFake()Z"), cancellable = true)
      private void neobridge$contents(
         GuiGraphics graphics, Slot slot, CallbackInfo ci, @Local(ordinal = 0) ItemStack stack, @Local @Nullable String count
      ) {
         if (ModelExt.drawsSlotContents(this.getClass())) {
            this.renderSlotContents(graphics, stack, slot, count);
            graphics.pose().popPose();
            ci.cancel();
         }
      }

      /** O jogo ja desenhou a casa: chama-se so pelos mixins dos mods que la injetam (a marca de item novo do Highlighter). */
      // shortcut: quem injete no HEAD e cancele ja nao impede o desenho; mudar se algum mod o fizer
      @Inject(
         method = "renderSlot",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/GuiGraphics;renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V", shift = At.Shift.AFTER)
      )
      private void neobridge$contentsDrawn(
         GuiGraphics graphics, Slot slot, CallbackInfo ci, @Local(ordinal = 0) ItemStack stack, @Local @Nullable String count
      ) {
         this.neobridge$drawn = true;
         this.renderSlotContents(graphics, stack, slot, count);
         this.neobridge$drawn = false;
      }
   }
}
