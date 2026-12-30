package dev.neobridge.mixin.client;

import dev.neobridge.ext.ParticlePhase;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.LevelTargetBundle;
import net.minecraft.client.renderer.RenderBuffers;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Cancellable;
import com.llamalad7.mixinextras.sugar.Local;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.FireworkParticles;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleEngine;
import net.minecraft.client.particle.ParticleRenderType;
import net.minecraft.client.particle.TerrainParticle;
import net.minecraft.client.renderer.LevelEventHandler;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.sounds.MusicInfo;
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.component.FireworkExplosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.ClientHooks;
import net.neoforged.neoforge.client.FireworkShapeFactoryRegistry;
import net.neoforged.neoforge.client.extensions.common.IClientBlockExtensions;
import net.neoforged.neoforge.common.extensions.IBlockStateExtension;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Particulas, sons e musica em que o NeoForge pergunta aos mods e a vanilla nao. */
public final class EffectHookMixins {
   private EffectHookMixins() {
   }
   /** IClientBlockExtensions, e os tipos de particula inventados por mods, que a vanilla guarda mas nunca desenha. */
   @Mixin(ParticleEngine.class)
   public abstract static class Engine {
      @Shadow
      @Final
      private static List<ParticleRenderType> RENDER_ORDER;
      @Shadow
      @Final
      private Map<ParticleRenderType, Queue<Particle>> particles;
      @Shadow
      protected ClientLevel level;

      @Shadow
      private static void renderParticleType(Camera camera, float partialTick, MultiBufferSource.BufferSource buffers, ParticleRenderType type, Queue<Particle> queue) {
         throw new AssertionError();
      }

      @Inject(
         method = "render(Lnet/minecraft/client/Camera;FLnet/minecraft/client/renderer/MultiBufferSource$BufferSource;)V",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;endBatch()V")
      )
      private void neobridge$modTypes(Camera camera, float partialTick, MultiBufferSource.BufferSource buffers, CallbackInfo ci) {
         this.particles.forEach((type, queue) -> {
            if (!ParticlePhase.skips(type) && type.renderType() != null && !queue.isEmpty() && !RENDER_ORDER.contains(type)) {
               renderParticleType(camera, partialTick, buffers, type, queue);
            }
         });
      }

      @WrapOperation(
         method = "render(Lnet/minecraft/client/Camera;FLnet/minecraft/client/renderer/MultiBufferSource$BufferSource;)V",
         at = @At(value = "INVOKE", target = "Ljava/util/Map;get(Ljava/lang/Object;)Ljava/lang/Object;", remap = false)
      )
      private Object neobridge$phase(Map<?, ?> particles, Object type, Operation<Object> original) {
         return ParticlePhase.skips(type) ? null : original.call(particles, type);
      }

      @ModifyExpressionValue(method = "destroy", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;shouldSpawnTerrainParticles()Z"))
      private boolean neobridge$destroy(boolean vanilla, @Local(argsOnly = true) BlockPos pos, @Local(argsOnly = true) BlockState state) {
         return !IClientBlockExtensions.of(state).addDestroyEffects(state, this.level, pos, (ParticleEngine)(Object)this);
      }
   }

   @Mixin(LevelRenderer.class)
   public abstract static class SolidBeforeWater {
      @Shadow
      @Final
      private Minecraft minecraft;
      @Shadow
      @Final
      private RenderBuffers renderBuffers;
      @Shadow
      @Final
      private LevelTargetBundle targets;

      @Inject(
         method = "method_62214",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;endBatch()V", ordinal = 0),
         slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/RenderType;waterMask()Lnet/minecraft/client/renderer/RenderType;"))
      )
      private void neobridge$solid(CallbackInfo ci, @Local(argsOnly = true) Camera camera, @Local(argsOnly = true) DeltaTracker delta) {
         if (this.targets.particles == null) {
            ParticlePhase.solid = true;
            try {
               this.minecraft.particleEngine.render(camera, delta.getGameTimeDeltaPartialTick(false), this.renderBuffers.bufferSource());
            } finally {
               ParticlePhase.solid = null;
            }
         }
      }

      @WrapOperation(
         method = "method_62213",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/particle/ParticleEngine;render(Lnet/minecraft/client/Camera;FLnet/minecraft/client/renderer/MultiBufferSource$BufferSource;)V")
      )
      private void neobridge$others(ParticleEngine engine, Camera camera, float partialTick, MultiBufferSource.BufferSource buffers, Operation<Void> original) {
         ParticlePhase.solid = this.targets.particles == null ? false : null;
         try {
            original.call(engine, camera, partialTick, buffers);
         } finally {
            ParticlePhase.solid = null;
         }
      }
   }

   @Mixin(Minecraft.class)
   public abstract static class HitEffects {
      @WrapWithCondition(
         method = "continueAttack",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/client/particle/ParticleEngine;crack(Lnet/minecraft/core/BlockPos;Lnet/minecraft/core/Direction;)V")
      )
      private boolean neobridge$hit(ParticleEngine engine, BlockPos pos, Direction side) {
         Minecraft self = (Minecraft)(Object)this;
         BlockState state = self.level.getBlockState(pos);
         return !IClientBlockExtensions.of(state).addHitEffects(state, self.level, self.hitResult, engine);
      }
   }

   @Mixin(TerrainParticle.class)
   public abstract static class Tint {
      @ModifyExpressionValue(
         method = "<init>(Lnet/minecraft/client/multiplayer/ClientLevel;DDDDDDLnet/minecraft/world/level/block/state/BlockState;Lnet/minecraft/core/BlockPos;)V",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z")
      )
      private boolean neobridge$tint(
         boolean grass, @Local(argsOnly = true) ClientLevel level, @Local(argsOnly = true) BlockState state, @Local(argsOnly = true) BlockPos pos
      ) {
         return !IClientBlockExtensions.of(state).areBreakingParticlesTinted(state, level, pos);
      }
   }

   @Mixin(LevelEventHandler.class)
   public abstract static class BreakSound {
      @Shadow
      @Final
      private Level level;

      @WrapOperation(method = "levelEvent", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getSoundType()Lnet/minecraft/world/level/block/SoundType;"))
      private SoundType neobridge$sound(BlockState state, Operation<SoundType> original, @Local(argsOnly = true) BlockPos pos) {
         return ((IBlockStateExtension)state).getSoundType(this.level, pos, null);
      }

      @ModifyExpressionValue(method = "levelEvent", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;isAir()Z"))
      private boolean neobridge$ownSound(boolean air, @Local BlockState state, @Local(argsOnly = true) BlockPos pos) {
         return air || IClientBlockExtensions.of(state).playBreakSound(state, this.level, pos);
      }
   }

   /** FireworkShapeFactoryRegistry: as formas de fogo de artificio dos mods. */
   @Mixin(FireworkParticles.Starter.class)
   public abstract static class Fireworks {
      @ModifyExpressionValue(
         method = "tick",
         at = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/component/FireworkExplosion;shape()Lnet/minecraft/world/item/component/FireworkExplosion$Shape;"),
         slice = @Slice(from = @At(value = "INVOKE", target = "Lnet/minecraft/world/item/component/FireworkExplosion;fadeColors()Lit/unimi/dsi/fastutil/ints/IntList;"))
      )
      private FireworkExplosion.Shape neobridge$shape(FireworkExplosion.Shape shape, @Local FireworkExplosion explosion) {
         FireworkShapeFactoryRegistry.Factory factory = FireworkShapeFactoryRegistry.get(shape);
         if (factory != null) {
            int[] colors = explosion.colors().toIntArray();
            factory.build(
               (FireworkParticles.Starter)(Object)this, explosion.hasTrail(), explosion.hasTwinkle(), colors.length == 0 ? new int[]{DyeColor.BLACK.getFireworkColor()} : colors,
               explosion.fadeColors().toIntArray()
            );
         }

         return shape;
      }
   }

   @Mixin(MusicManager.class)
   public abstract static class Music {
      @Shadow
      private SoundInstance currentMusic;
      @Shadow
      private int nextSongDelay;

      @Shadow
      public abstract void stopPlaying();

      @ModifyExpressionValue(method = "tick", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Minecraft;getSituationalMusic()Lnet/minecraft/client/sounds/MusicInfo;"))
      private MusicInfo neobridge$select(MusicInfo music, @Cancellable CallbackInfo ci) {
         MusicInfo chosen = ClientHooks.selectMusic(music, this.currentMusic);
         if (chosen == null) {
            if (this.currentMusic != null) {
               this.stopPlaying();
            }

            this.nextSongDelay = 0;
            ci.cancel();
         }

         return chosen;
      }
   }
}
