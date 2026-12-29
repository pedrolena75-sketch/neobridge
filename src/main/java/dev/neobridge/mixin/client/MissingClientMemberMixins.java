package dev.neobridge.mixin.client;

import com.google.common.collect.ImmutableMap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.mojang.math.Transformation;
import dev.neobridge.compat.client.ButtonParts;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.Camera;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.blockentity.ChestRenderer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.ChestType;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.extensions.IBakedModelExtension;
import net.neoforged.neoforge.common.extensions.IBlockGetterExtension;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Mais metodos que o NeoForge acrescenta a classes de cliente. */
public final class MissingClientMemberMixins {
   private MissingClientMemberMixins() {
   }

   /** Os baus dos mods escolhem a sua textura redefinindo getMaterial. */
   @Mixin(ChestRenderer.class)
   public abstract static class ChestTexture<T extends BlockEntity> {
      @Shadow
      private boolean xmasTextures;

      protected Material getMaterial(T chest, ChestType type) {
         return Sheets.chooseMaterial(chest, type, this.xmasTextures);
      }

      @WrapOperation(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/Sheets;chooseMaterial(Lnet/minecraft/world/level/block/entity/BlockEntity;Lnet/minecraft/world/level/block/state/properties/ChestType;Z)Lnet/minecraft/client/resources/model/Material;"))
      private Material neobridge$own(BlockEntity chest, ChestType type, boolean christmas, Operation<Material> original) {
         return this.getMaterial((T)chest, type);
      }
   }

   @Mixin(Camera.class)
   public abstract static class Roll {
      @Shadow
      @Final
      private Quaternionf rotation;
      @Shadow
      @Final
      private Vector3f forwards;
      @Shadow
      @Final
      private Vector3f up;
      @Shadow
      @Final
      private Vector3f left;
      @Unique
      private float neobridge$roll;

      @Shadow
      protected abstract void setRotation(float yaw, float pitch);

      protected void setRotation(float yaw, float pitch, float roll) {
         this.setRotation(yaw, pitch);
         this.neobridge$roll = roll;
         this.rotation.rotateZ(-roll * (float)(Math.PI / 180.0));
         this.forwards.set(0.0F, 0.0F, -1.0F).rotate(this.rotation);
         this.up.set(0.0F, 1.0F, 0.0F).rotate(this.rotation);
         this.left.set(-1.0F, 0.0F, 0.0F).rotate(this.rotation);
      }

      public float getRoll() {
         return this.neobridge$roll;
      }
   }

   @Mixin(Particle.class)
   public abstract static class ParticlePlace {
      @Shadow
      protected double x;
      @Shadow
      protected double y;
      @Shadow
      protected double z;

      @Shadow
      public abstract AABB getBoundingBox();

      public AABB getRenderBoundingBox(float partialTick) {
         return this.getBoundingBox().inflate(1.0);
      }

      public Vec3 getPos() {
         return new Vec3(this.x, this.y, this.z);
      }
   }

   @Mixin(VertexFormat.class)
   public abstract static class Format {
      @Shadow
      @Final
      private List<VertexFormatElement> elements;
      @Shadow
      @Final
      private List<String> names;

      public ImmutableMap<String, VertexFormatElement> getElementMapping() {
         ImmutableMap.Builder<String, VertexFormatElement> out = ImmutableMap.builder();
         for (int i = 0; i < this.elements.size(); i++) {
            out.put(this.names.get(i), this.elements.get(i));
         }

         return out.build();
      }

      public boolean hasPosition() {
         return this.neobridge$has(VertexFormatElement.Usage.POSITION);
      }

      public boolean hasNormal() {
         return this.neobridge$has(VertexFormatElement.Usage.NORMAL);
      }

      public boolean hasColor() {
         return this.neobridge$has(VertexFormatElement.Usage.COLOR);
      }

      public boolean hasUV(int which) {
         return this.elements.stream().anyMatch(e -> e.usage() == VertexFormatElement.Usage.UV && e.index() == which);
      }

      @Unique
      private boolean neobridge$has(VertexFormatElement.Usage usage) {
         return this.elements.stream().anyMatch(e -> e.usage() == usage);
      }
   }

   @Mixin(Button.Builder.class)
   public abstract static class ButtonBuilder {
      public Button build(Function<Button.Builder, Button> maker) {
         return maker.apply((Button.Builder)(Object)this);
      }
   }

   /** O construtor Button(Builder) do NeoForge tambem leva a dica do Builder (ver ButtonParts). */
   @Mixin(Button.class)
   public abstract static class ButtonTooltip {
      @Inject(method = "<init>", at = @At("TAIL"))
      private void neobridge$tooltip(CallbackInfo ci) {
         ButtonParts.applyTooltip((Button)(Object)this);
      }
   }

   @Mixin(PlayerRenderer.class)
   public abstract static class Hands {
      @Shadow
      public abstract void renderRightHand(PoseStack pose, MultiBufferSource buffers, int light, ResourceLocation skin, boolean sleeve);

      @Shadow
      public abstract void renderLeftHand(PoseStack pose, MultiBufferSource buffers, int light, ResourceLocation skin, boolean sleeve);

      public void renderRightHand(PoseStack pose, MultiBufferSource buffers, int light, ResourceLocation skin, boolean sleeve, AbstractClientPlayer player) {
         this.renderRightHand(pose, buffers, light, skin, sleeve);
      }

      public void renderLeftHand(PoseStack pose, MultiBufferSource buffers, int light, ResourceLocation skin, boolean sleeve, AbstractClientPlayer player) {
         this.renderLeftHand(pose, buffers, light, skin, sleeve);
      }
   }

   @Mixin(BlockModelShaper.class)
   public abstract static class ParticleTexture {
      @Shadow
      public abstract BakedModel getBlockModel(BlockState state);

      public TextureAtlasSprite getTexture(BlockState state, Level level, BlockPos pos) {
         IBakedModelExtension model = (IBakedModelExtension)this.getBlockModel(state);
         return model.getParticleIcon(model.getModelData(level, pos, state, ((IBlockGetterExtension)level).getModelData(pos)));
      }
   }

   @Mixin(Transformation.class)
   public abstract static class Normals {
      @Shadow
      @Final
      private Matrix4f matrix;
      @Unique
      private Matrix3f neobridge$normal;

      public Matrix3f getNormalMatrix() {
         if (this.neobridge$normal == null) {
            this.neobridge$normal = new Matrix3f(this.matrix).invert().transpose();
         }

         return this.neobridge$normal;
      }
   }

   @Mixin(RenderType.class)
   public abstract static class ChunkLayer {
      public final int getChunkLayerId() {
         return RenderType.chunkBufferLayers().indexOf(this);
      }
   }
}
