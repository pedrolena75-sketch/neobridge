package dev.neobridge.mixin.ext.client;

import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import dev.neobridge.compat.DisplayContextExt;
import dev.neobridge.compat.client.ModdedTransforms;
import dev.neobridge.loader.EnumExtender;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.font.providers.GlyphProviderType;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.block.model.ItemTransform;
import net.minecraft.client.renderer.block.model.ItemTransforms;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.neoforged.fml.common.asm.enumextension.IExtensibleEnum;
import net.neoforged.neoforge.client.IArmPoseTransformer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** A metade do cliente do ExtensibleEnumMixins: as poses de braco e os contextos de desenho que os mods juntam. */
public final class ExtensibleEnumClientMixins {
   private ExtensibleEnumClientMixins() {
   }

   @Mixin(value = {HumanoidModel.ArmPose.class, GlyphProviderType.class, VertexFormatElement.Usage.class}, targets = "net.minecraft.client.gui.Gui$HeartType")
   public abstract static class Plain implements IExtensibleEnum {
   }

   @Mixin(HumanoidModel.class)
   public abstract static class Arms {
      @Inject(method = "poseRightArm", at = @At("TAIL"))
      private void neobridge$right(HumanoidRenderState state, HumanoidModel.ArmPose pose, CallbackInfo ci) {
         this.neobridge$pose(state, pose, HumanoidArm.RIGHT);
      }

      @Inject(method = "poseLeftArm", at = @At("TAIL"))
      private void neobridge$left(HumanoidRenderState state, HumanoidModel.ArmPose pose, CallbackInfo ci) {
         this.neobridge$pose(state, pose, HumanoidArm.LEFT);
      }

      @Unique
      private void neobridge$pose(HumanoidRenderState state, HumanoidModel.ArmPose pose, HumanoidArm arm) {
         if (EnumExtender.extra(pose) instanceof IArmPoseTransformer transformer) {
            transformer.applyTransform((HumanoidModel<?>)(Object)this, state, arm);
         }
      }
   }

   @Mixin(ItemTransforms.class)
   public abstract static class Transforms implements ModdedTransforms {
      @Unique
      private Map<ItemDisplayContext, ItemTransform> neobridge$modded;

      @Shadow
      public abstract ItemTransform getTransform(ItemDisplayContext context);

      @Inject(method = "<init>", at = @At("RETURN"))
      private void neobridge$fromMod(CallbackInfo ci) {
         this.neobridge$modded = ModdedTransforms.takePending();
      }

      @Override
      public Map<ItemDisplayContext, ItemTransform> neobridge$modded() {
         return this.neobridge$modded;
      }

      @Override
      public void neobridge$setModded(Map<ItemDisplayContext, ItemTransform> modded) {
         this.neobridge$modded = modded;
      }

      public com.google.common.collect.ImmutableMap<ItemDisplayContext, ItemTransform> moddedTransforms() {
         return this.neobridge$modded == null ? com.google.common.collect.ImmutableMap.of() : com.google.common.collect.ImmutableMap.copyOf(this.neobridge$modded);
      }

      @Inject(method = "getTransform", at = @At("HEAD"), cancellable = true)
      private void neobridge$getModded(ItemDisplayContext context, CallbackInfoReturnable<ItemTransform> cir) {
         if (EnumExtender.isAdded(context)) {
            ItemTransform own = this.neobridge$modded == null ? null : this.neobridge$modded.get(context);
            ItemDisplayContext fallback = ((DisplayContextExt)(Object)context).fallback();
            cir.setReturnValue(own != null ? own : fallback == null ? ItemTransform.NO_TRANSFORM : this.getTransform(fallback));
         }
      }
   }

   @Mixin(ItemTransforms.Deserializer.class)
   public abstract static class TransformsReader {
      @Shadow
      private ItemTransform getTransform(JsonDeserializationContext context, JsonObject json, ItemDisplayContext type) {
         throw new AssertionError();
      }

      @ModifyReturnValue(
         method = "deserialize(Lcom/google/gson/JsonElement;Ljava/lang/reflect/Type;Lcom/google/gson/JsonDeserializationContext;)Lnet/minecraft/client/renderer/block/model/ItemTransforms;",
         at = @At("RETURN")
      )
      private ItemTransforms neobridge$readModded(ItemTransforms transforms, @Local(argsOnly = true) JsonElement json, @Local(argsOnly = true) JsonDeserializationContext context) {
         Map<ItemDisplayContext, ItemTransform> modded = new HashMap<>();
         for (ItemDisplayContext type : ItemDisplayContext.values()) {
            if (EnumExtender.isAdded(type)) {
               ItemTransform own = this.getTransform(context, json.getAsJsonObject(), type);
               if (own != ItemTransform.NO_TRANSFORM) {
                  modded.put(type, own);
               }
            }
         }

         if (!modded.isEmpty()) {
            ((ModdedTransforms)(Object)transforms).neobridge$setModded(modded);
         }

         return transforms;
      }
   }
}
