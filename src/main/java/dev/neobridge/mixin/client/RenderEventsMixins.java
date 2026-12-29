package dev.neobridge.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalBooleanRef;
import com.mojang.blaze3d.framegraph.FrameGraphBuilder;
import com.mojang.blaze3d.resource.GraphicsResourceAllocator;
import com.mojang.blaze3d.resource.RenderTargetDescriptor;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import dev.neobridge.client.ClientRenderBridge;
import dev.neobridge.ext.SoundStreams;
import java.util.HashMap;
import java.util.Map;
import java.util.SequencedMap;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.model.SkullModelBase;
import net.minecraft.client.model.geom.EntityModelSet;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.MapRenderer;
import net.minecraft.client.renderer.RenderBuffers;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.state.MapRenderState;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.AudioStream;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.SkullBlock;
import net.minecraft.world.level.saveddata.maps.MapDecoration;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.neoforged.fml.ModLoader;
import net.neoforged.neoforge.client.event.FrameGraphSetupEvent;
import net.neoforged.neoforge.client.event.RegisterMaterialAtlasesEvent;
import net.neoforged.neoforge.client.event.RegisterRenderBuffersEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundSourceEvent;
import net.neoforged.neoforge.client.event.sound.PlayStreamingSourceEvent;
import net.neoforged.neoforge.client.renderstate.RenderStateExtensions;
import net.neoforged.neoforge.common.NeoForge;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Eventos do desenho e do som que o NeoForge dispara de dentro do jogo. */
public final class RenderEventsMixins {
   private RenderEventsMixins() {
   }
   @Mixin(RenderBuffers.class)
   public abstract static class Buffers {
      @ModifyArg(
         method = "<init>",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/MultiBufferSource;immediateWithBuffers(Ljava/util/SequencedMap;Lcom/mojang/blaze3d/vertex/ByteBufferBuilder;)Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;", ordinal = 0)
      )
      private SequencedMap<RenderType, ByteBufferBuilder> neobridge$buffers(SequencedMap<RenderType, ByteBufferBuilder> buffers) {
         ModLoader.postEvent(new RegisterRenderBuffersEvent(buffers));
         return buffers;
      }
   }

   @Mixin(ModelManager.class)
   public abstract static class Atlases {
      @ModifyExpressionValue(
         method = "<init>",
         at = @At(value = "FIELD", target = "Lnet/minecraft/client/resources/model/ModelManager;VANILLA_ATLASES:Ljava/util/Map;")
      )
      private Map<ResourceLocation, ResourceLocation> neobridge$atlases(Map<ResourceLocation, ResourceLocation> vanilla) {
         Map<ResourceLocation, ResourceLocation> all = new HashMap<>(vanilla);
         ModLoader.postEvent(new RegisterMaterialAtlasesEvent(all));
         return Map.copyOf(all);
      }
   }

   @Mixin(SoundEngine.class)
   public abstract static class Sources {
      @WrapOperation(
         method = "play",
         at = @At(value = "INVOKE", target = "Ljava/util/concurrent/CompletableFuture;thenAccept(Ljava/util/function/Consumer;)Ljava/util/concurrent/CompletableFuture;", ordinal = 0, remap = false)
      )
      private CompletableFuture<Void> neobridge$source(
         CompletableFuture<?> future, Consumer<?> consumer, Operation<CompletableFuture<Void>> original, @Local(argsOnly = true) SoundInstance sound, @Local ChannelAccess.ChannelHandle handle
      ) {
         SoundEngine engine = (SoundEngine)(Object)this;
         return original.call(future, consumer).thenRun(() -> handle.execute(channel -> NeoForge.EVENT_BUS.post(new PlaySoundSourceEvent(engine, sound, channel))));
      }

      @WrapOperation(
         method = "play",
         at = @At(value = "INVOKE", target = "Ljava/util/concurrent/CompletableFuture;thenAccept(Ljava/util/function/Consumer;)Ljava/util/concurrent/CompletableFuture;", ordinal = 1, remap = false)
      )
      private CompletableFuture<Void> neobridge$streaming(
         CompletableFuture<?> future, Consumer<?> consumer, Operation<CompletableFuture<Void>> original, @Local(argsOnly = true) SoundInstance sound, @Local ChannelAccess.ChannelHandle handle
      ) {
         SoundEngine engine = (SoundEngine)(Object)this;
         return original.call(future, consumer).thenRun(() -> handle.execute(channel -> NeoForge.EVENT_BUS.post(new PlayStreamingSourceEvent(engine, sound, channel))));
      }

      @WrapOperation(method = "play", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/sounds/SoundBufferLibrary;getStream(Lnet/minecraft/resources/ResourceLocation;Z)Ljava/util/concurrent/CompletableFuture;"))
      private CompletableFuture<AudioStream> neobridge$stream(
         SoundBufferLibrary buffers, ResourceLocation path, boolean looping, Operation<CompletableFuture<AudioStream>> original, @Local(argsOnly = true) SoundInstance instance, @Local Sound sound
      ) {
         return SoundStreams.overrides(instance) ? ((SoundStreams)instance).getStream(buffers, sound, looping) : original.call(buffers, path, looping);
      }
   }

   @Mixin(SoundInstance.class)
   public interface Streams extends SoundStreams {
   }

   @Mixin(SkullBlockRenderer.class)
   public abstract static class SkullModels {
      @WrapMethod(method = "createModel")
      private static SkullModelBase neobridge$skull(EntityModelSet models, SkullBlock.Type type, Operation<SkullModelBase> original) {
         var factory = ClientRenderBridge.SKULLS.get(type);
         return factory == null ? original.call(models, type) : factory.apply(models);
      }
   }

   @Mixin(LevelRenderer.class)
   public abstract static class FrameGraph {
      @Shadow
      @Final
      private LevelTargetBundle targets;

      @Inject(method = "renderLevel", at = @At(value = "INVOKE", target = "Lcom/mojang/blaze3d/framegraph/FrameGraphBuilder;addPass(Ljava/lang/String;)Lcom/mojang/blaze3d/framegraph/FramePass;", ordinal = 0))
      private void neobridge$frameGraph(
         GraphicsResourceAllocator allocator, DeltaTracker delta, boolean outline, Camera camera, GameRenderer renderer, Matrix4f modelView, Matrix4f projection, CallbackInfo ci,
         @Local FrameGraphBuilder builder, @Local RenderTargetDescriptor descriptor, @Local Frustum frustum, @Local ProfilerFiller profiler, @Local(ordinal = 3) LocalBooleanRef outlines
      ) {
         FrameGraphSetupEvent event = NeoForge.EVENT_BUS
            .post(new FrameGraphSetupEvent(builder, this.targets, descriptor, frustum, camera, modelView, projection, delta, profiler));
         if (event.isOutlineProcessingEnabled()) {
            outlines.set(true);
         }
      }
   }

   @Mixin(EntityRenderer.class)
   public abstract static class EntityStates {
      @Inject(method = "createRenderState(Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/client/renderer/entity/state/EntityRenderState;", at = @At("RETURN"))
      private void neobridge$modifiers(Entity entity, float partialTick, CallbackInfoReturnable<EntityRenderState> cir) {
         RenderStateExtensions.onUpdateEntityRenderState((EntityRenderer<Entity, EntityRenderState>)(Object)this, entity, cir.getReturnValue());
      }
   }

   @Mixin(MapRenderer.class)
   public abstract static class MapStates {
      @Inject(method = "extractRenderState", at = @At(value = "INVOKE", target = "Ljava/util/List;clear()V", remap = false))
      private void neobridge$map(MapId id, MapItemSavedData data, MapRenderState state, CallbackInfo ci) {
         RenderStateExtensions.onUpdateMapRenderState(data, state);
      }

      @ModifyArg(method = "extractRenderState", at = @At(value = "INVOKE", target = "Ljava/util/List;add(Ljava/lang/Object;)Z", remap = false))
      private Object neobridge$decoration(
         Object decorationState, @Local(argsOnly = true) MapItemSavedData data, @Local(argsOnly = true) MapRenderState state, @Local MapDecoration decoration
      ) {
         return RenderStateExtensions.onUpdateMapDecorationRenderState(decoration.type(), data, state, (MapRenderState.MapDecorationRenderState)decorationState);
      }
   }
}
