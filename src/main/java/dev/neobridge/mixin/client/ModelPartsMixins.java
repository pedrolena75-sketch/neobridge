package dev.neobridge.mixin.client;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.injector.ModifyReceiver;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Transformation;
import dev.neobridge.compat.client.ModelParts;
import java.util.List;
import java.util.Map;
import net.fabricmc.fabric.impl.client.model.loading.BakedModelsHooks;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.block.model.BlockElement;
import net.minecraft.client.renderer.block.model.BlockElementFace;
import net.minecraft.client.renderer.block.model.BlockModel;
import net.minecraft.client.renderer.block.model.FaceBakery;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.block.model.TextureSlots;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ModelBakery;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelState;
import net.minecraft.client.resources.model.SimpleBakedModel;
import net.minecraft.client.resources.model.UnbakedModel;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.context.ContextMap;
import net.neoforged.neoforge.client.RenderTypeGroup;
import net.neoforged.neoforge.client.extensions.IUnbakedModelExtension;
import net.neoforged.neoforge.client.model.ExtraFaceData;
import net.neoforged.neoforge.client.model.NeoForgeModelProperties;
import net.neoforged.neoforge.client.model.QuadTransformers;
import net.neoforged.neoforge.client.model.UnbakedModelParser;
import net.neoforged.neoforge.common.util.TransformationHelper;
import org.apache.commons.lang3.mutable.MutableObject;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** As pecas dos modelos JSON com o que o NeoForge lhes junta (ver ModelParts). */
public final class ModelPartsMixins {
   private ModelPartsMixins() {
   }
   @Mixin(BlockModel.class)
   public abstract static class Block implements ModelParts.Block, IUnbakedModelExtension {
      @Shadow
      @Final
      private List<BlockElement> elements;
      @Shadow
      @Nullable
      private UnbakedModel parent;
      @Unique
      private Transformation neobridge$root;
      @Unique
      private RenderTypeGroup neobridge$renderType;
      @Unique
      private Map<String, Boolean> neobridge$visibility;

      /** O ultimo adaptador que se junta e o primeiro a ser perguntado: por isso entra mesmo antes do create(). */
      @ModifyReceiver(method = "<clinit>", at = @At(value = "INVOKE", target = "Lcom/google/gson/GsonBuilder;create()Lcom/google/gson/Gson;", remap = false))
      private static GsonBuilder neobridge$adapters(GsonBuilder builder) {
         return builder.registerTypeHierarchyAdapter(UnbakedModel.class, new UnbakedModelParser.Deserializer())
            .registerTypeAdapter(Transformation.class, new TransformationHelper.Deserializer());
      }

      @Inject(method = "<init>", at = @At("TAIL"))
      @SuppressWarnings("unchecked")
      private void neobridge$created(CallbackInfo ci) {
         Object[] extra = ModelParts.take(ModelParts.Block.class);
         if (extra != null) {
            this.neobridge$setProperties((Transformation)extra[1], (RenderTypeGroup)extra[2], (Map<String, Boolean>)extra[3]);
         }
      }

      /** O jogo so chama isto no modelo de cima. Sem nada do NeoForge na familia segue pelo caminho da vanilla. */
      @Inject(method = "bake", at = @At("HEAD"), cancellable = true)
      private void neobridge$bake(
         TextureSlots slots, ModelBaker baker, ModelState state, boolean ambientOcclusion, boolean blockLight, ItemTransforms transforms, CallbackInfoReturnable<BakedModel> cir
      ) {
         ContextMap properties = IUnbakedModelExtension.getTopAdditionalProperties((UnbakedModel)(Object)this);
         if (!properties.params.isEmpty()) {
            cir.setReturnValue(this.bake(slots, baker, state, ambientOcclusion, blockLight, transforms, properties));
         }
      }

      @Override
      public BakedModel bake(
         TextureSlots slots, ModelBaker baker, ModelState state, boolean ambientOcclusion, boolean blockLight, ItemTransforms transforms, ContextMap properties
      ) {
         return this.elements.isEmpty() && this.parent != null
            ? ((IUnbakedModelExtension)this.parent).bake(slots, baker, state, ambientOcclusion, blockLight, transforms, properties)
            : ModelParts.bakeElements(
               this.elements, slots, baker.sprites(), state, ambientOcclusion, blockLight, true, transforms,
               properties.getOrDefault(NeoForgeModelProperties.TRANSFORM, Transformation.identity()),
               properties.getOrDefault(NeoForgeModelProperties.RENDER_TYPE, RenderTypeGroup.EMPTY)
            );
      }

      @Override
      public void fillAdditionalProperties(ContextMap.Builder properties) {
         NeoForgeModelProperties.fillRootTransformProperty(properties, this.neobridge$root);
         if (this.neobridge$renderType != null) {
            NeoForgeModelProperties.fillRenderTypeProperty(properties, this.neobridge$renderType);
         }

         if (this.neobridge$visibility != null) {
            NeoForgeModelProperties.fillPartVisibilityProperty(properties, this.neobridge$visibility);
         }
      }

      @Override
      public void neobridge$setProperties(Transformation root, RenderTypeGroup renderType, Map<String, Boolean> visibility) {
         this.neobridge$root = root;
         this.neobridge$renderType = renderType;
         this.neobridge$visibility = visibility;
      }
   }

   @Mixin(BlockModel.Deserializer.class)
   public abstract static class BlockJson {
      @ModifyReturnValue(
         method = "deserialize(Lcom/google/gson/JsonElement;Ljava/lang/reflect/Type;Lcom/google/gson/JsonDeserializationContext;)Lnet/minecraft/client/renderer/block/model/BlockModel;",
         at = @At("RETURN")
      )
      private BlockModel neobridge$properties(BlockModel model, JsonElement element, java.lang.reflect.Type type, JsonDeserializationContext context) {
         JsonObject json = element.getAsJsonObject();
         if (json.has("transform") || json.has("render_type") || json.has("visibility")) {
            ((ModelParts.Block)model).neobridge$setProperties(
               NeoForgeModelProperties.deserializeRootTransform(json, context),
               NeoForgeModelProperties.deserializeRenderType(json),
               NeoForgeModelProperties.deserializePartVisibility(json)
            );
         }

         return model;
      }
   }

   @Mixin(BlockElement.class)
   public abstract static class Element implements ModelParts.Element {
      @Shadow
      @Final
      public Map<net.minecraft.core.Direction, BlockElementFace> faces;
      @Unique
      private ExtraFaceData neobridge$faceData = ExtraFaceData.DEFAULT;

      @Inject(method = "<init>(Lorg/joml/Vector3f;Lorg/joml/Vector3f;Ljava/util/Map;Lnet/minecraft/client/renderer/block/model/BlockElementRotation;ZI)V", at = @At("TAIL"))
      private void neobridge$created(CallbackInfo ci) {
         Object[] extra = ModelParts.take(ModelParts.Element.class);
         if (extra != null) {
            this.neobridge$faceData = (ExtraFaceData)extra[1];
         }

         this.faces.values().forEach(face -> ((ModelParts.Face)(Object)face).parent().setValue((BlockElement)(Object)this));
      }

      @Override
      public ExtraFaceData getFaceData() {
         return this.neobridge$faceData;
      }

      @Override
      public void setFaceData(ExtraFaceData data) {
         this.neobridge$faceData = java.util.Objects.requireNonNull(data);
      }
   }

   @Mixin(BlockElement.Deserializer.class)
   public abstract static class ElementJson {
      @ModifyReturnValue(
         method = "deserialize(Lcom/google/gson/JsonElement;Ljava/lang/reflect/Type;Lcom/google/gson/JsonDeserializationContext;)Lnet/minecraft/client/renderer/block/model/BlockElement;",
         at = @At("RETURN")
      )
      private BlockElement neobridge$faceData(BlockElement built, JsonElement json) {
         JsonElement data = json.getAsJsonObject().get("neoforge_data");
         if (data != null) {
            ((ModelParts.Element)built).setFaceData(ExtraFaceData.read(data, ExtraFaceData.DEFAULT));
         }

         return built;
      }
   }

   @Mixin(BlockElementFace.class)
   public abstract static class Face implements ModelParts.Face {
      @Unique
      private ExtraFaceData neobridge$faceData;
      @Unique
      private MutableObject<BlockElement> neobridge$parent;

      @Inject(method = "<init>", at = @At("TAIL"))
      @SuppressWarnings("unchecked")
      private void neobridge$created(CallbackInfo ci) {
         Object[] extra = ModelParts.take(ModelParts.Face.class);
         this.neobridge$faceData = extra == null ? null : (ExtraFaceData)extra[1];
         this.neobridge$parent = extra == null || extra[2] == null ? new MutableObject<>() : (MutableObject<BlockElement>)extra[2];
      }

      @Override
      public ExtraFaceData faceData() {
         if (this.neobridge$faceData != null) {
            return this.neobridge$faceData;
         }

         BlockElement element = this.neobridge$parent.getValue();
         return element != null ? ((ModelParts.Element)element).getFaceData() : ExtraFaceData.DEFAULT;
      }

      @Override
      public MutableObject<BlockElement> parent() {
         return this.neobridge$parent;
      }

      @Override
      public void neobridge$setFaceData(ExtraFaceData data) {
         this.neobridge$faceData = data;
      }
   }

   @Mixin(BlockElementFace.Deserializer.class)
   public abstract static class FaceJson {
      @ModifyReturnValue(
         method = "deserialize(Lcom/google/gson/JsonElement;Ljava/lang/reflect/Type;Lcom/google/gson/JsonDeserializationContext;)Lnet/minecraft/client/renderer/block/model/BlockElementFace;",
         at = @At("RETURN")
      )
      private BlockElementFace neobridge$faceData(BlockElementFace face, JsonElement json) {
         JsonElement data = json.getAsJsonObject().get("neoforge_data");
         if (data != null) {
            ((ModelParts.Face)(Object)face).neobridge$setFaceData(ExtraFaceData.read(data, null));
         }

         return face;
      }
   }

   /** A luz, a cor e a sombra que o modelo pede para cada face (texturas que brilham no escuro). */
   @Mixin(FaceBakery.class)
   public abstract static class Bakery {
      @ModifyReturnValue(method = "bakeQuad", at = @At("RETURN"))
      private static BakedQuad neobridge$faceData(BakedQuad quad, @Local(argsOnly = true) BlockElementFace face) {
         net.neoforged.neoforge.client.ClientHooks.fillNormal(quad.getVertices(), quad.getDirection());
         ExtraFaceData data = ((ModelParts.Face)(Object)face).faceData();
         if (!ExtraFaceData.DEFAULT.equals(data)) {
            ((ModelParts.Quad)quad).neobridge$setAmbientOcclusion(data.ambientOcclusion());
            QuadTransformers.applyingLightmap(data.blockLight(), data.skyLight()).processInPlace(quad);
            QuadTransformers.applyingColor(data.color()).processInPlace(quad);
         }

         return quad;
      }
   }

   @Mixin(BakedQuad.class)
   public abstract static class Quad implements ModelParts.Quad {
      @Unique
      private boolean neobridge$flat;

      @Inject(method = "<init>", at = @At("TAIL"))
      private void neobridge$created(CallbackInfo ci) {
         Object[] extra = ModelParts.take(ModelParts.Quad.class);
         if (extra != null) {
            this.neobridge$flat = !(Boolean)extra[1];
         }
      }

      @Override
      public boolean hasAmbientOcclusion() {
         return !this.neobridge$flat;
      }

      @Override
      public void neobridge$setAmbientOcclusion(boolean value) {
         this.neobridge$flat = !value;
      }
   }

   /** Com ModelRenderTypes por bloco e o RenderTypedModel nos outros modelos: aqui a camada fica no proprio modelo. */
   @Mixin(SimpleBakedModel.class)
   public abstract static class Baked implements ModelParts.Baked {
      @Unique
      private RenderTypeGroup neobridge$renderTypes = RenderTypeGroup.EMPTY;

      @Inject(method = "<init>", at = @At("TAIL"))
      private void neobridge$created(CallbackInfo ci) {
         Object[] extra = ModelParts.take(ModelParts.Baked.class);
         if (extra != null) {
            this.neobridge$renderTypes = (RenderTypeGroup)extra[1];
         }
      }

      @Override
      public RenderTypeGroup neobridge$renderTypes() {
         return this.neobridge$renderTypes;
      }

      @Override
      public void neobridge$setRenderTypes(RenderTypeGroup group) {
         this.neobridge$renderTypes = group;
      }
   }

   /** O "right_rotation" das posicoes na mao: uma segunda rotacao, depois da escala. */
   @Mixin(ItemTransform.class)
   public abstract static class Display implements ModelParts.Display {
      public Vector3f rightRotation;

      @Inject(method = "<init>", at = @At("TAIL"))
      private void neobridge$created(CallbackInfo ci) {
         Object[] extra = ModelParts.take(ModelParts.Display.class);
         this.rightRotation = extra == null ? new Vector3f() : new Vector3f((Vector3f)extra[1]);
      }

      @Inject(method = "apply", at = @At("TAIL"))
      private void neobridge$rightRotation(boolean leftHand, PoseStack poseStack, CallbackInfo ci) {
         if (this.rightRotation.lengthSquared() != 0.0F) {
            int side = leftHand ? -1 : 1;
            poseStack.mulPose(TransformationHelper.quatFromXYZ(this.rightRotation.x(), this.rightRotation.y() * side, this.rightRotation.z() * side, true));
         }
      }

      @Override
      public void neobridge$setRightRotation(Vector3f rotation) {
         this.rightRotation = rotation;
      }
   }

   @Mixin(ItemTransform.Deserializer.class)
   public abstract static class DisplayJson {
      @ModifyReturnValue(
         method = "deserialize(Lcom/google/gson/JsonElement;Ljava/lang/reflect/Type;Lcom/google/gson/JsonDeserializationContext;)Lnet/minecraft/client/renderer/block/model/ItemTransform;",
         at = @At("RETURN")
      )
      private ItemTransform neobridge$rightRotation(ItemTransform transform, JsonElement json) {
         if (json.getAsJsonObject().has("right_rotation")) {
            ((ModelParts.Display)transform).neobridge$setRightRotation(ModelParts.vector(json.getAsJsonObject(), "right_rotation"));
         }

         return transform;
      }
   }

   /** Os leitores de modelos dos mods tem de estar prontos antes de a Fabric API comecar a preparar os plugins dela, no mesmo ponto. */
   @Mixin(value = ModelManager.class, priority = 900)
   public abstract static class Loaders {
      @Inject(method = "reload", at = @At("HEAD"))
      private void neobridge$loaders(CallbackInfoReturnable<?> cir) {
         UnbakedModelParser.init();
      }
   }

   @Mixin(ModelBakery.BakingResult.class)
   public abstract static class Result {
      /** O componente que o NeoForge junta ao record: os modelos do RegisterAdditional, que aqui e a Fabric API que coze. */
      public Map<ResourceLocation, BakedModel> standaloneModels() {
         Map<ResourceLocation, BakedModel> extra = ((BakedModelsHooks)this).fabric_getExtraModels();
         return extra == null ? dev.neobridge.client.ClientRenderBridge.standaloneModels : extra;
      }
   }
}
